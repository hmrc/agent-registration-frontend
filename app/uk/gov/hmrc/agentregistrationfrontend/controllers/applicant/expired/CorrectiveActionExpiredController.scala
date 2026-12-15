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

package uk.gov.hmrc.agentregistrationfrontend.controllers.applicant.expired

import play.api.mvc.Action
import play.api.mvc.AnyContent
import play.api.mvc.MessagesControllerComponents
import uk.gov.hmrc.agentregistration.shared.ApplicationState
import uk.gov.hmrc.agentregistrationfrontend.action.applicant.ApplicantActions
import uk.gov.hmrc.agentregistrationfrontend.controllers.applicant.FrontendController
import uk.gov.hmrc.agentregistrationfrontend.views.html.applicant.expired.CorrectiveActionExpiredPage
import uk.gov.hmrc.common.shared.util.SafeEquals.===

import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CorrectiveActionExpiredController @Inject() (
  mcc: MessagesControllerComponents,
  actions: ApplicantActions,
  view: CorrectiveActionExpiredPage
)
extends FrontendController(mcc, actions):

  private val baseAction: ActionBuilderWithData[DataWithApplication] = actions
    .getApplication
    .ensure(
      condition =
        implicit request =>
          request
            .agentApplication
            .riskingOutcomeApplication
            .isDefined,
      resultWhenConditionNotMet =
        implicit request =>
          logger.warn(s"Cannot view corrective action expired page because application has not yet had a risking outcome so the clock should not be running, redirecting to landing page so user can be directed to where they should be")
          Redirect(AppRoutes.apply.AgentApplicationController.landing)
    )
    .ensure(
      condition =
        implicit request =>
          request
            .agentApplication
            .applicationState === ApplicationState.Expired,
      resultWhenConditionNotMet =
        implicit request =>
          logger.warn(s"Cannot view expired page because application state is ${request.agentApplication.applicationState.toString} which is not the Expired state")
          Redirect(AppRoutes.apply.AgentApplicationController.applicationStatus)
    )

  def show: Action[AnyContent] = baseAction:
    implicit request =>
      Ok(view())

  def submit: Action[AnyContent] = baseAction:
    implicit request =>
      Redirect(AppRoutes.apply.DeleteApplicationController.show)
