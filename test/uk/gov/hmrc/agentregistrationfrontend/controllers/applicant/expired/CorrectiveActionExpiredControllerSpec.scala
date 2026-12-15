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

import play.api.libs.ws.DefaultBodyReadables.*
import play.api.libs.ws.WSResponse
import uk.gov.hmrc.agentregistration.shared.AgentApplicationLlp
import uk.gov.hmrc.agentregistration.shared.ApplicationState
import uk.gov.hmrc.agentregistrationfrontend.controllers.applicant.ApplyStubHelper
import uk.gov.hmrc.agentregistrationfrontend.testsupport.ControllerSpec

class CorrectiveActionExpiredControllerSpec
extends ControllerSpec:

  private val path: String = "/agent-registration/apply/expired/application-result-expired"

  object agentApplication:

    val unsubmitted: AgentApplicationLlp = tdAll.agentApplicationLlp.afterGrsDataReceived

    val stillInProgress: AgentApplicationLlp = tdAll.agentApplicationLlp.afterRiskingCompletedFixable

    val afterCorrectiveActionExpired: AgentApplicationLlp = tdAll
      .agentApplicationLlp
      .afterRiskingCompletedFixable
      .copy(applicationState = ApplicationState.Expired)

  "routes should have correct paths and methods" in:
    AppRoutes.apply.expired.CorrectiveActionExpiredController.show shouldBe Call(
      method = "GET",
      url = path
    )
    AppRoutes.apply.expired.CorrectiveActionExpiredController.submit shouldBe Call(
      method = "POST",
      url = path
    )
    AppRoutes.apply.expired.CorrectiveActionExpiredController.submit.url shouldBe AppRoutes.apply.expired.CorrectiveActionExpiredController.show.url

  s"GET $path when application has expired status and is Fixable Failure should render the expired application page" in:
    ApplyStubHelper.stubsForAuthAction(agentApplication.afterCorrectiveActionExpired)
    val response: WSResponse = get(path)
    response.status shouldBe Status.OK
    response.parseBodyAsJsoupDocument.title() shouldBe "You cannot make changes to this application - Apply for an agent services account - GOV.UK"
    ApplyStubHelper.verifyConnectorsForAuthAction()

  s"GET $path, when a fixable failure application is still in progress, should redirect to the application status page" in:
    ApplyStubHelper.stubsForAuthAction(agentApplication.stillInProgress)
    val response: WSResponse = get(path)
    response.status shouldBe Status.SEE_OTHER
    response.body[String] shouldBe Constants.EMPTY_STRING
    response.header("Location") shouldBe Some(AppRoutes.apply.AgentApplicationController.applicationStatus.url)
    ApplyStubHelper.verifyConnectorsForAuthAction()

  s"GET $path, when the application has not yet been risked, should redirect to the application landing page" in:
    ApplyStubHelper.stubsForAuthAction(agentApplication.unsubmitted)
    val response: WSResponse = get(path)
    response.status shouldBe Status.SEE_OTHER
    response.body[String] shouldBe Constants.EMPTY_STRING
    response.header("Location") shouldBe Some(AppRoutes.apply.AgentApplicationController.landing.url)
    ApplyStubHelper.verifyConnectorsForAuthAction()
