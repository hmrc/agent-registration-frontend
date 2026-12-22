/*
 * Copyright 2025 HM Revenue & Customs
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package uk.gov.hmrc.agentregistrationfrontend.testonly.controllers.applicant

import com.softwaremill.quicklens.*
import play.api.libs.json.Json
import play.api.mvc.Action
import play.api.mvc.AnyContent
import play.api.mvc.MessagesControllerComponents
import uk.gov.hmrc.agentregistration.shared.AgentApplicationId
import uk.gov.hmrc.agentregistration.shared.AgentApplication
import uk.gov.hmrc.agentregistration.shared.AgentApplicationFormat.restFormat
import uk.gov.hmrc.agentregistration.shared.individual.IndividualProvidedDetailsFormat.restFormat
import uk.gov.hmrc.agentregistration.shared.AgentType
import uk.gov.hmrc.agentregistration.shared.ApplicationReference
import uk.gov.hmrc.agentregistration.shared.BusinessType
import uk.gov.hmrc.agentregistration.shared.UserRole
import uk.gov.hmrc.agentregistration.shared.individual.IndividualProvidedDetails
import uk.gov.hmrc.agentregistration.shared.risking.RiskingOutcomeApplication
import uk.gov.hmrc.agentregistrationfrontend.action.applicant.ApplicantActions
import uk.gov.hmrc.agentregistrationfrontend.config.AppConfig
import uk.gov.hmrc.agentregistrationfrontend.controllers.applicant.FrontendController
import uk.gov.hmrc.agentregistrationfrontend.model.BusinessTypeAnswer
import uk.gov.hmrc.agentregistrationfrontend.services.SessionService.*
import uk.gov.hmrc.agentregistrationfrontend.testonly.services.TestApplicationService
import uk.gov.hmrc.agentregistrationfrontend.testonly.services.TestRiskingService
import uk.gov.hmrc.agentregistrationfrontend.testonly.views.html.ShowRecentApplicationsPage
import uk.gov.hmrc.agentregistrationfrontend.testonly.views.html.ShowAgentApplicationsTilePage
import uk.gov.hmrc.agentregistrationfrontend.connectors.IndividualProvidedDetailsConnector
import uk.gov.hmrc.agentregistrationfrontend.testonly.action.TestOnlyActions
import uk.gov.hmrc.agentregistrationfrontend.testonly.connectors.TestAgentRegistrationConnector

import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import javax.inject.Inject
import javax.inject.Singleton
import scala.concurrent.Future
import scala.jdk.DurationConverters.*

@Singleton
class TestOnlyController @Inject() (
  mcc: MessagesControllerComponents,
  actions: ApplicantActions,
  testAgentRegistrationConnector: TestAgentRegistrationConnector,
  testOnlyActions: TestOnlyActions,
  showRecentApplicationsPage: ShowRecentApplicationsPage,
  showAgentApplicationsTilePage: ShowAgentApplicationsTilePage,
  individualProvidedDetailsConnector: IndividualProvidedDetailsConnector,
  testRiskingService: TestRiskingService,
  testApplicationService: TestApplicationService,
  clock: Clock,
  appConfig: AppConfig
)
extends FrontendController(mcc, actions):

  def startNewApplication: Action[AnyContent] = actions
    .action:
      implicit request =>
        // Implementation for starting a new application and signing out any stale sessions goes here
        Redirect(AppRoutes.apply.AgentApplicationController.startRegistration.url).withNewSession

  def showAgentApplication: Action[AnyContent] = actions
    .getApplication: request =>
      Ok(Json.prettyPrint(Json.toJson(request.agentApplication)))

  def showRecentAgentApplications(
    page: Int,
    pageSize: Int
  ): Action[AnyContent] = actions
    .action
    .async:
      implicit request =>
        for
          applications <- testAgentRegistrationConnector.getRecentApplications(page, pageSize)
          applicationsWithIndividuals: Seq[(AgentApplication, List[IndividualProvidedDetails])] <- Future.sequence:
            applications.map: agentApplication =>
              testAgentRegistrationConnector
                .findIndividuals(agentApplication.agentApplicationId)
                .map(individuals => (agentApplication, individuals))
          submittedRiskingResultsFilenames <- testRiskingService.listSubmittedRiskingResultsFilenames()
        yield Ok(showRecentApplicationsPage(
          applicationsWithIndividuals,
          submittedRiskingResultsFilenames,
          page,
          pageSize
        ))

  def showAgentApplicationById(agentApplicationId: AgentApplicationId): Action[AnyContent] =
    testOnlyActions
      .getApplication(agentApplicationId):
        implicit request: RequestWithData[TestOnlyActions.DataWithApplication] =>
          Ok(Json.prettyPrint(Json.toJson(request.agentApplication)))

  /** Kept only so old bookmarked/shared links keep working — resolves the application's reference and redirects to `showAgentApplicationDetailsByReference`,
    * which is now the actual details page.
    */
  def showAgentApplicationTile(agentApplicationId: AgentApplicationId): Action[AnyContent] =
    testOnlyActions
      .getApplication(agentApplicationId):
        implicit request: RequestWithData[TestOnlyActions.DataWithApplication] =>
          Redirect(AppRoutes.testOnly.applicant.TestOnlyController.showAgentApplicationDetailsByReference(request.agentApplication.applicationReference))

  def showAgentApplicationDetailsByReference(applicationReference: ApplicationReference): Action[AnyContent] = testOnlyActions
    .getApplication(applicationReference)
    .refine:
      implicit request: RequestWithData[TestOnlyActions.DataWithApplication] =>
        testAgentRegistrationConnector
          .findIndividuals(request.get[AgentApplication].agentApplicationId)
          .map(request.add)
    .async:
      implicit request: RequestWithData[List[IndividualProvidedDetails] *: TestOnlyActions.DataWithApplication] =>
        for
          findRiskingResultsFilesResponse <- testRiskingService.findRiskingResultsFilesByReference(
            applicationReferences = Seq(request.get[AgentApplication].applicationReference),
            personReferences = request.get[List[IndividualProvidedDetails]].map(_.personReference)
          )
          unprocessedRiskingResultsFilenames <- testRiskingService.getUnprocessedAvailableFiles()
        yield Ok(showAgentApplicationsTilePage(
          agentApplication = request.get[AgentApplication],
          individuals = request.get[List[IndividualProvidedDetails]],
          findRiskingResultsFilesResponse = findRiskingResultsFilesResponse,
          unprocessedRiskingResultsFilenames = unprocessedRiskingResultsFilenames
        ))

  def expireApplicationNow(applicationReference: ApplicationReference): Action[AnyContent] = testOnlyActions
    .getApplication(applicationReference)
    .async:
      implicit request: RequestWithData[TestOnlyActions.DataWithApplication] =>
        val newApplicationExpiresAt: Instant = Instant.now(clock).minus(Duration.ofDays(1))
        val newCreatedAt: Instant = newApplicationExpiresAt.minus(appConfig.daysToSubmitApplication.toJava)
        testAgentRegistrationConnector
          .upsertAgentApplication(
            request.get[AgentApplication]
              .modify(_.createdAt)
              .using(_ => newCreatedAt)
              .modify(_.applicationExpiresAt)
              .using(_.map(_ => newApplicationExpiresAt))
          )
          .map(_ => Redirect(applicationDetailsUrlWithTimersAnchor(applicationReference)))

  def expireCorrectiveActionNow(applicationReference: ApplicationReference): Action[AnyContent] = testOnlyActions
    .getApplication(applicationReference)
    .async:
      implicit request: RequestWithData[TestOnlyActions.DataWithApplication] =>
        val yesterday: LocalDate = LocalDate.now(clock).minusDays(1)
        testAgentRegistrationConnector
          .upsertAgentApplication(
            request.get[AgentApplication]
              .modify(_.riskingOutcomeApplication)
              .using:
                _.map:
                  case failedFixable: RiskingOutcomeApplication.FailedFixable => failedFixable.copy(correctiveActionExpiryDate = yesterday)
                  case failedNonFixable: RiskingOutcomeApplication.FailedNonFixable => failedNonFixable.copy(correctiveActionExpiryDate = yesterday)
                  case approved: RiskingOutcomeApplication.Approved => approved
          )
          .map(_ => Redirect(applicationDetailsUrlWithTimersAnchor(applicationReference)))

  def endPostExpiryGracePeriodNow(applicationReference: ApplicationReference): Action[AnyContent] = testOnlyActions
    .getApplication(applicationReference)
    .async:
      implicit request: RequestWithData[TestOnlyActions.DataWithApplication] =>
        val agentApplication: AgentApplication = request.get[AgentApplication]
        val oneMinuteAgo: Instant = Instant.now(clock).minusSeconds(60)
        val shift: Duration = agentApplication.postExpiryGracePeriodEndsAt
          .map(postExpiryGracePeriodEndsAt => Duration.between(oneMinuteAgo, postExpiryGracePeriodEndsAt))
          .getOrElse(Duration.ZERO)
        testAgentRegistrationConnector
          .upsertAgentApplication(
            agentApplication
              .modify(_.postExpiryGracePeriodEndsAt)
              .using(_.map(_ => oneMinuteAgo))
              .modify(_.expiredAt)
              .using(_.map(_.minus(shift)))
          )
          .map(_ => Redirect(applicationDetailsUrlWithTimersAnchor(applicationReference)))

  private val daysLeftWithinExpiryReminderWindow: Long = 5

  def moveIntoExpiryReminderWindow(applicationReference: ApplicationReference): Action[AnyContent] = testOnlyActions
    .getApplication(applicationReference)
    .async:
      implicit request: RequestWithData[TestOnlyActions.DataWithApplication] =>
        val newApplicationExpiresAt: Instant = Instant.now(clock).plus(Duration.ofDays(daysLeftWithinExpiryReminderWindow))
        val newCreatedAt: Instant = newApplicationExpiresAt.minus(appConfig.daysToSubmitApplication.toJava)
        testAgentRegistrationConnector
          .upsertAgentApplication(
            request.get[AgentApplication]
              .modify(_.createdAt)
              .using(_ => newCreatedAt)
              .modify(_.applicationExpiresAt)
              .using(_.map(_ => newApplicationExpiresAt))
              .modify(_.expiryReminderEmailSentAt)
              .setTo(None)
          )
          .map(_ => Redirect(applicationDetailsUrlWithTimersAnchor(applicationReference)))

  def moveCorrectiveActionIntoExpiryReminderWindow(applicationReference: ApplicationReference): Action[AnyContent] = testOnlyActions
    .getApplication(applicationReference)
    .async:
      implicit request: RequestWithData[TestOnlyActions.DataWithApplication] =>
        val newCorrectiveActionExpiryDate: LocalDate = LocalDate.now(clock).plusDays(daysLeftWithinExpiryReminderWindow)
        testAgentRegistrationConnector
          .upsertAgentApplication(
            request.get[AgentApplication]
              .modify(_.riskingOutcomeApplication)
              .using:
                _.map:
                  case failedFixable: RiskingOutcomeApplication.FailedFixable => failedFixable.copy(correctiveActionExpiryDate = newCorrectiveActionExpiryDate)
                  case failedNonFixable: RiskingOutcomeApplication.FailedNonFixable => failedNonFixable
                  case approved: RiskingOutcomeApplication.Approved => approved
              .modify(_.expiryReminderEmailSentAt)
              .setTo(None)
          )
          .map(_ => Redirect(applicationDetailsUrlWithTimersAnchor(applicationReference)))

  def resetEmailMarkers(applicationReference: ApplicationReference): Action[AnyContent] = testOnlyActions
    .getApplication(applicationReference)
    .async:
      implicit request: RequestWithData[TestOnlyActions.DataWithApplication] =>
        testAgentRegistrationConnector
          .upsertAgentApplication(
            request.get[AgentApplication]
              .modify(_.expiryReminderEmailSentAt)
              .setTo(None)
              .modify(_.expiredEmailSentAt)
              .setTo(None)
              .modify(_.deletionEmailSentAt)
              .setTo(None)
          )
          .map(_ => Redirect(applicationDetailsUrlWithTimersAnchor(applicationReference)))

  def showApplicationEmails(applicationReference: ApplicationReference): Action[AnyContent] = action.async:
    implicit request =>
      testApplicationService.findApplicationEmails(applicationReference).map:
        case Some(applicationEmails) => Ok(Json.prettyPrint(applicationEmails))
        case None => Ok(s"No application found for applicationReference: ${applicationReference.value}")

  def previewApplicationEmail(
    applicationReference: ApplicationReference,
    templateId: String
  ): Action[AnyContent] = action.async:
    implicit request =>
      testApplicationService.previewApplicationEmail(applicationReference, templateId).map:
        case Some(html) => Ok(html).as(HTML)
        case None =>
          Ok(s"No $templateId email can be built for applicationReference ${applicationReference.value}: no verified email address, or the dates it needs are not set")

  private def applicationDetailsUrlWithTimersAnchor(applicationReference: ApplicationReference): String =
    s"${AppRoutes.testOnly.applicant.TestOnlyController.showAgentApplicationDetailsByReference(applicationReference).url}#timers"

  def showIndividualsForApplication: Action[AnyContent] = actions
    .getApplication
    .async:
      implicit request =>
        individualProvidedDetailsConnector
          .findAll(request.get[AgentApplication].agentApplicationId)
          .map: individuals =>
            Ok(Json.prettyPrint(Json.toJson(individuals)))

  def addAgentTypeToSession(
    agentType: AgentType
  ): Action[AnyContent] = actions.action:
    implicit request =>
      Ok("agent type added to session")
        .addToSession(agentType)

  def addBusinessTypeToSession(
    businessType: BusinessTypeAnswer
  ): Action[AnyContent] = actions.action:
    implicit request =>
      Ok("business type added to session")
        .addToSession(AgentType.UkTaxAgent)
        .addToSession(businessType)

  def addPartnershipTypeToSession(
    partnershipType: BusinessType.Partnership
  ): Action[AnyContent] = actions.action:
    implicit request =>
      Ok("partnership type added to session")
        .addToSession(AgentType.UkTaxAgent)
        .addToSession(BusinessTypeAnswer.PartnershipType)
        .addSession(partnershipType)

  def addUserRoleToSession(
    userRole: UserRole
  ): Action[AnyContent] = actions.action:
    implicit request =>
      Ok("user role added to session")
        .addToSession(AgentType.UkTaxAgent)
        .addToSession(BusinessTypeAnswer.LimitedCompany) // in specs we are always adding Director
        .addToSession(userRole)

  def addAgentApplicationIdToSession(
    agentApplicationId: AgentApplicationId
  ): Action[AnyContent] = actions.action:
    implicit request =>
      Ok("agent applicationId added to session")
        .addToSession(agentApplicationId)
