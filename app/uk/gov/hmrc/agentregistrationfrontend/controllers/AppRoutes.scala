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

package uk.gov.hmrc.agentregistrationfrontend.controllers
// scalafix:off DisableSyntax

import uk.gov.hmrc.agentregistrationfrontend.controllers.routes as rootRoutes
import uk.gov.hmrc.agentregistrationfrontend.controllers.applicant.routes as applyRoutes
import uk.gov.hmrc.agentregistrationfrontend.controllers.applicant.aboutyourbusiness.routes as aboutyourbusinessRoutes
import uk.gov.hmrc.agentregistrationfrontend.controllers.applicant.amls.routes as amlsRoutes
import uk.gov.hmrc.agentregistrationfrontend.controllers.applicant.amls.api.routes as amlsApiRoutes
import uk.gov.hmrc.agentregistrationfrontend.controllers.applicant.checkfailed.routes as entitycheckfailedRoutes
import uk.gov.hmrc.agentregistrationfrontend.controllers.applicant.expired.routes as applicantExpiredRoutes
import uk.gov.hmrc.agentregistrationfrontend.controllers.applicant.applicantcontactdetails.routes as applicantcontactdetailsRoutes
import uk.gov.hmrc.agentregistrationfrontend.controllers.applicant.agentdetails.routes as agentdetailsRoutes
import uk.gov.hmrc.agentregistrationfrontend.controllers.applicant.listdetails.routes as listdetailsRoutes
import uk.gov.hmrc.agentregistrationfrontend.controllers.applicant.listdetails.soletrader.routes as listdetailsSoleTraderRoutes
import uk.gov.hmrc.agentregistrationfrontend.controllers.applicant.listdetails.nonincorporated.routes as listdetailsNonIncorporatedRoutes
import uk.gov.hmrc.agentregistrationfrontend.controllers.applicant.listdetails.incorporated.routes as listdetailsIncorporatedRoutes
import uk.gov.hmrc.agentregistrationfrontend.controllers.applicant.listdetails.otherrelevantindividuals.routes as listdetailsOthersRoutes
import uk.gov.hmrc.agentregistrationfrontend.controllers.applicant.listdetails.link.routes as listdetailsLinkRoutes
import uk.gov.hmrc.agentregistrationfrontend.controllers.applicant.listdetails.progress.routes as listdetailsProgressRoutes
import uk.gov.hmrc.agentregistrationfrontend.controllers.applicant.listdetails.providedbyapplicant.routes as listdetailsProvideDetailsRoutes
import uk.gov.hmrc.agentregistrationfrontend.controllers.applicant.internal.routes as internalRoutes
import uk.gov.hmrc.agentregistrationfrontend.controllers.individual.routes as providedetailsRoutes
import uk.gov.hmrc.agentregistrationfrontend.controllers.individual.riskingoutcome.routes as individualRiskingOutcomeRoutes
import uk.gov.hmrc.agentregistrationfrontend.controllers.individual.riskingoutcome.fixablefailures.routes as individualFixableFailuresRoutes
import uk.gov.hmrc.agentregistrationfrontend.controllers.individual.riskingoutcome.fixablefailures.provideddetails.routes as fixProvidedDetailsRoutes
import uk.gov.hmrc.agentregistrationfrontend.controllers.individual.internal.routes as internalIndividualRoutes
import uk.gov.hmrc.agentregistrationfrontend.testonly.controllers.routes as testOnlyRoutes
import uk.gov.hmrc.agentregistrationfrontend.testonly.controllers.applicant.routes as testOnlyApplicantRoutes
import uk.gov.hmrc.agentregistrationfrontend.testonly.controllers.individual.routes as testOnlyIndividualRoutes
import uk.gov.hmrc.agentregistrationfrontend.controllers.applicant.fixablefailures.routes as fixableFailuresRoutes
import uk.gov.hmrc.agentregistrationfrontend.controllers.applicant.fixablefailures.amlsfailure.routes as fixableAmlsRoutes
import uk.gov.hmrc.agentregistrationfrontend.controllers.applicant.fixablefailures.entityfailures.routes as fixableEntityFailuresRoutes
import uk.gov.hmrc.agentregistrationfrontend.controllers.applicant.fixablefailures.individualfailures.routes as fixableIndividualsRoutes
import uk.gov.hmrc.agentregistrationfrontend.controllers.applicant.fixablefailures.soletraderfailures.routes as fixableSoleTraderFailuresRoutes
import uk.gov.hmrc.agentregistrationfrontend.controllers.applicant.fixablefailures.soletraderfailures.provideddetails.routes as fixableSoleTraderProvidedDetailsRoutes

/** All application routes centralized in one place for convenience and clarity. It helps avoid naming conflicts and makes route management easier.
  *
  * Please add new controllers here.
  */
object AppRoutes:

  val SignOutController = rootRoutes.SignOutController

  object apply:

    val AgentApplicationController = applyRoutes.AgentApplicationController
    val TaskListController = applyRoutes.TaskListController
    val SaveForLaterController = applyRoutes.SaveForLaterController
    val HmrcStandardForAgentsController = applyRoutes.HmrcStandardForAgentsController
    val DeclarationController = applyRoutes.DeclarationController
    val NotAgentLoginController = applyRoutes.NotAgentLoginController
    val DeleteApplicationController = applyRoutes.DeleteApplicationController

    object aboutyourbusiness:

      val AgentTypeController = aboutyourbusinessRoutes.AgentTypeController
      val NonUkAgentController = aboutyourbusinessRoutes.NonUkAgentController
      val TypeOfSignInController = aboutyourbusinessRoutes.TypeOfSignInController
      val PartnershipTypeController = aboutyourbusinessRoutes.PartnershipTypeController
      val BusinessTypeSessionController = aboutyourbusinessRoutes.BusinessTypeSessionController
      val UserRoleController = aboutyourbusinessRoutes.UserRoleController
      val CheckYourAnswersController = aboutyourbusinessRoutes.CheckYourAnswersController
      val ConfirmDeleteAndStartAgainController = aboutyourbusinessRoutes.ConfirmDeleteAndStartAgainController
      val OtherBusinessTypeController = aboutyourbusinessRoutes.OtherBusinessTypeController

    object amls:

      object api:

        val NotificationFromUpscanController = amlsApiRoutes.NotificationFromUpscanController
        val EvidenceDownloadController = amlsApiRoutes.EvidenceDownloadController

      val CheckYourAnswersController = amlsRoutes.CheckYourAnswersController
      val AmlsSupervisorController = amlsRoutes.AmlsSupervisorController
      val AmlsEvidenceUploadController = amlsRoutes.AmlsEvidenceUploadController
      val AmlsRegistrationNumberController = amlsRoutes.AmlsRegistrationNumberController

    object applicantcontactdetails:

      val ApplicantNameController = applicantcontactdetailsRoutes.ApplicantNameController
      val CheckYourAnswersController = applicantcontactdetailsRoutes.CheckYourAnswersController
      val EmailAddressController = applicantcontactdetailsRoutes.EmailAddressController
      val TelephoneNumberController = applicantcontactdetailsRoutes.TelephoneNumberController

    object agentdetails:

      val AgentBusinessNameController = agentdetailsRoutes.AgentBusinessNameController
      val AgentTelephoneNumberController = agentdetailsRoutes.AgentTelephoneNumberController
      val AgentEmailAddressController = agentdetailsRoutes.AgentEmailAddressController
      val AgentCorrespondenceAddressController = agentdetailsRoutes.AgentCorrespondenceAddressController
      val CheckYourAnswersController = agentdetailsRoutes.CheckYourAnswersController

    object listdetails:

      val CheckYourAnswersController = listdetailsRoutes.CheckYourAnswersController

      object soletrader:

        val ProveIdentityController = listdetailsSoleTraderRoutes.ProveIdentityController
        val AskOwnerToProveIdentityController = listdetailsSoleTraderRoutes.AskOwnerToProveIdentityController

      object nonincorporated:

        val NumberOfPartnersController = listdetailsNonIncorporatedRoutes.NumberOfPartnersController
        val NumberOfPartnersResponsibleForTaxController = listdetailsNonIncorporatedRoutes.NumberOfPartnersResponsibleForTaxController
        val EnterKeyIndividualController = listdetailsNonIncorporatedRoutes.EnterKeyIndividualController
        val ChangeKeyIndividualController = listdetailsNonIncorporatedRoutes.ChangeKeyIndividualController
        val RemoveKeyIndividualController = listdetailsNonIncorporatedRoutes.RemoveKeyIndividualController
        val CheckYourAnswersController = listdetailsNonIncorporatedRoutes.CheckYourAnswersController

      object otherrelevantindividuals:

        val ConfirmOtherRelevantIndividualsController = listdetailsOthersRoutes.ConfirmOtherRelevantIndividualsController
        val EnterOtherRelevantIndividualController = listdetailsOthersRoutes.EnterOtherRelevantIndividualController
        val ChangeOtherRelevantIndividualController = listdetailsOthersRoutes.ChangeOtherRelevantIndividualController
        val RemoveOtherRelevantIndividualController = listdetailsOthersRoutes.RemoveOtherRelevantIndividualController
        val CheckYourAnswersController = listdetailsOthersRoutes.CheckYourAnswersController
        val MandatoryRelevantIndividualsController = listdetailsOthersRoutes.MandatoryRelevantIndividualsController

      object incoporated:

        val CompaniesHouseOfficersController = listdetailsIncorporatedRoutes.CompaniesHouseOfficersController
        val EnterCompaniesHouseOfficerController = listdetailsIncorporatedRoutes.EnterCompaniesHouseOfficerController
        val CheckYourAnswersController = listdetailsIncorporatedRoutes.CheckYourAnswersController
        val RemoveCompaniesHouseOfficerController = listdetailsIncorporatedRoutes.RemoveCompaniesHouseOfficerController

      object link:

        val LinkStartPageController = listdetailsLinkRoutes.LinkStartPageController
        val LinkController = listdetailsLinkRoutes.LinkController

      object progress:

        val CheckProgressController = listdetailsProgressRoutes.CheckProgressController

      object providedbyapplicant:

        val SelectIndividualController = listdetailsProvideDetailsRoutes.SelectIndividualController
        val TelephoneNumberController = listdetailsProvideDetailsRoutes.TelephoneNumberController
        val EmailAddressController = listdetailsProvideDetailsRoutes.EmailAddressController
        val ApplicantProvidedDoBController = listdetailsProvideDetailsRoutes.ApplicantProvidedDoBController
        val ApplicantProvidedNinoController = listdetailsProvideDetailsRoutes.ApplicantProvidedNinoController
        val SaUtrController = listdetailsProvideDetailsRoutes.SaUtrController
        val CheckYourAnswersController = listdetailsProvideDetailsRoutes.CheckYourAnswersController

    object checkfailed:

      val SoleTraderHasNoSaUtrController = entitycheckfailedRoutes.SoleTraderHasNoSaUtrController
      val CanNotRegisterController = entitycheckfailedRoutes.CanNotRegisterController
      val CanNotConfirmIdentityController = entitycheckfailedRoutes.CanNotConfirmIdentityController
      val UnableToConfirmBusinessDetailsController = entitycheckfailedRoutes.UnableToConfirmBusinessDetailsController
      val AgentAlreadySubscribedController = entitycheckfailedRoutes.AgentAlreadySubscribedController

    object internal:

      val InitiateAgentApplicationController = internalRoutes.InitiateAgentApplicationController
      val GrsController = internalRoutes.GrsController
      val AddressLookupCallbackController = internalRoutes.AddressLookupCallbackController
      val RefusalToDealWithController = internalRoutes.RefusalToDealWithController
      val GlobalAsaEnrolmentCheckController = internalRoutes.GlobalAsaEnrolmentCheckController
      val DeceasedController = internalRoutes.DeceasedController
      val UnifiedCustomerRegistryController = internalRoutes.UnifiedCustomerRegistryController

    object expired:

      val UnsubmittedApplicationController = applicantExpiredRoutes.UnsubmittedApplicationController
      val UnsubmittedApplicationDeletedController = applicantExpiredRoutes.UnsubmittedApplicationDeletedController
      val CorrectiveActionExpiredController = applicantExpiredRoutes.CorrectiveActionExpiredController

  object fixablefailures:

    val FixableTaskListController = fixableFailuresRoutes.FixableTaskListController
    val SaveForLaterController = fixableFailuresRoutes.SaveForLaterController
    val DeclarationController = fixableFailuresRoutes.DeclarationController

    object amlsfailure:

      val FixableAmlsDetailsController = fixableAmlsRoutes.FixableAmlsDetailsController
      val AmlsEvidenceUploadController = fixableAmlsRoutes.AmlsEvidenceUploadController
      val AmlsSupervisorController = fixableAmlsRoutes.AmlsSupervisorController
      val AmlsRegistrationNumberController = fixableAmlsRoutes.AmlsRegistrationNumberController
      val CheckYourAnswersController = fixableAmlsRoutes.CheckYourAnswersController

    object entityfailures:
      val FixableEntityFailuresController = fixableEntityFailuresRoutes.FixableEntityFailuresController

    object individualfailures:
      val FixableIndividualsController = fixableIndividualsRoutes.FixableIndividualsController

    object soletraderfailures:

      val FixableSoleTraderFailureController = fixableSoleTraderFailuresRoutes.FixableSoleTraderFailureController
      val FixIndividualProvidedDetailsController = fixableSoleTraderFailuresRoutes.FixIndividualProvidedDetailsController

      object provideddetails:

        val CheckYourAnswersController = fixableSoleTraderProvidedDetailsRoutes.CheckYourAnswersController
        val IndividualDateOfBirthController = fixableSoleTraderProvidedDetailsRoutes.IndividualDateOfBirthController
        val IndividualNinoController = fixableSoleTraderProvidedDetailsRoutes.IndividualNinoController
        val IndividualSaUtrController = fixableSoleTraderProvidedDetailsRoutes.IndividualSaUtrController

  object providedetails:

    val StartController = providedetailsRoutes.StartController
    val ExitController = providedetailsRoutes.ExitController
    val IndividualTelephoneNumberController = providedetailsRoutes.IndividualTelephoneNumberController
    val IndividualEmailAddressController = providedetailsRoutes.IndividualEmailAddressController
    val IndividualDateOfBirthController = providedetailsRoutes.IndividualDateOfBirthController
    val IndividualNinoController = providedetailsRoutes.IndividualNinoController
    val IndividualSaUtrController = providedetailsRoutes.IndividualSaUtrController
    val IndividualApproveApplicantController = providedetailsRoutes.IndividualApproveApplicantController
    val IndividualHmrcStandardForAgentsController = providedetailsRoutes.IndividualHmrcStandardForAgentsController
    val CheckYourAnswersController = providedetailsRoutes.CheckYourAnswersController
    val IndividualConfirmationController = providedetailsRoutes.IndividualConfirmationController
    val MatchIndividualProvidedDetailsController = providedetailsRoutes.MatchIndividualProvidedDetailsController
    val NameMatchingController = providedetailsRoutes.NameMatchingController
    val ContactApplicantController = providedetailsRoutes.ContactApplicantController
    val NotAgentCredentialController = providedetailsRoutes.NotAgentCredentialController

    object riskingoutcome:

      val RiskingOutcomeController = individualRiskingOutcomeRoutes.RiskingOutcomeController

      object fixablefailures:

        val FixableTaskListController = individualFixableFailuresRoutes.FixableTaskListController
        val FixableIndividualFailureController = individualFixableFailuresRoutes.FixableIndividualFailureController
        val FixIndividualProvidedDetailsController = individualFixableFailuresRoutes.FixIndividualProvidedDetailsController
        val DeclarationController = individualFixableFailuresRoutes.DeclarationController
        val IndividualConfirmationController = individualFixableFailuresRoutes.IndividualConfirmationController
        val SaveForLaterController = individualFixableFailuresRoutes.SaveForLaterController

        object provideddetails:

          val CheckYourAnswersController = fixProvidedDetailsRoutes.CheckYourAnswersController
          val IndividualDateOfBirthController = fixProvidedDetailsRoutes.IndividualDateOfBirthController
          val IndividualNinoController = fixProvidedDetailsRoutes.IndividualNinoController
          val IndividualSaUtrController = fixProvidedDetailsRoutes.IndividualSaUtrController

    object internal:
      val UcrIndividualController = internalIndividualRoutes.UcrIndividualController

  object testOnly:

    val TestOnlyController = testOnlyRoutes.TestOnlyController
    val EmailVerificationPasscodesController = testOnlyRoutes.EmailVerificationPasscodesController

    object applicant:

      val TestOnlyController = testOnlyApplicantRoutes.TestOnlyController
      val GrsStubController = testOnlyApplicantRoutes.GrsStubController
      val FastForwardController = testOnlyApplicantRoutes.FastForwardController

    object individual:
      val TestOnlyController = testOnlyIndividualRoutes.TestOnlyController
