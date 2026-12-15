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

package uk.gov.hmrc.agentregistrationfrontend.views.applicant.expired

import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import uk.gov.hmrc.agentregistrationfrontend.testsupport.ViewSpec
import uk.gov.hmrc.agentregistrationfrontend.views.html.applicant.expired.CorrectiveActionExpiredPage

class CorrectiveActionExpiredPageSpec
extends ViewSpec:

  val viewTemplate: CorrectiveActionExpiredPage = app.injector.instanceOf[CorrectiveActionExpiredPage]
  implicit val doc: Document = Jsoup.parse(viewTemplate().body)
  private val heading: String = "You cannot make changes to this application"

  "CorrectiveActionExpiredPage should have expected content" in:
    doc.mainContent shouldContainContent
      """
        |You cannot make changes to this application
        |You did not complete the actions by the date we gave you.
        |We have kept a record of all the information we used to make the decision.
        |You can:
        |delete this application and apply again
        |request a review or appeal the decision (opens in new tab)
        |Delete and apply again
        |Finish and sign out
        |"""
        .stripMargin

  "CorrectiveActionExpiredPage should have the correct title" in:
    doc.title() shouldBe s"$heading - Apply for an agent services account - GOV.UK"

  "CorrectiveActionExpiredPage should render a form with correct action" in:
    val form = doc.mainContent.selectOrFail("form").selectOnlyOneElementOrFail()
    form.attr("method") shouldBe "POST"
    form.attr("action") shouldBe AppRoutes.apply.expired.CorrectiveActionExpiredController.submit.url

  "CorrectiveActionExpiredPage should render a button to post the form" in:
    doc.select("form button[type=submit]").text() shouldBe "Delete and apply again"

  "CorrectiveActionExpiredPage should render a link to finish and sign out" in:
    behavesLikePageWithFinishedAndSignOutLink(doc)
