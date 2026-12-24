/*
 * Copyright 2026 HM Revenue & Customs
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

package uk.gov.hmrc.perftests.example

import io.gatling.core.Predef.*
import io.gatling.core.session.Expression
import io.gatling.core.session.el.*
import io.gatling.http.Predef.*
import io.gatling.http.request.builder.HttpRequestBuilder
import uk.gov.hmrc.performance.conf.ServicesConfiguration

object MigratedUserRequests extends ServicesConfiguration {

  val baseUrl: String             = baseUrlFor("crs-fatca-fi-management-frontend")
  val baseUrlAuth: String         = baseUrlFor("auth-frontend")
  val route: String               = "/manage-your-crs-and-fatca-financial-institutions"
  val authRoute: String           = "/auth-login-stub/gg-sign-in"
  val baseUrlRegistration: String = baseUrlFor("crs-fatca-registration-frontend")
  val routeRegistration: String   = "/register-for-crs-and-fatca"
  val provideContactUrl: String   = routeRegistration + "/provide-contact"
  val amazonUrlPattern            = """action="(.*?)""""

  def inputSelectorByName(name: String): Expression[String] = s"input[name='$name']"

  val postMigratedUserAuthLoginCredentials: HttpRequestBuilder =
    http("Enter Auth login credentials")
      .post(baseUrlAuth + authRoute)
      .formParam("authorityId", "".el[String])
      .formParam("redirectionUrl", (baseUrl + route).el[String])
      .formParam("credentialStrength", "strong".el[String])
      .formParam("confidenceLevel", "50".el[String])
      .formParam("affinityGroup", "Organisation".el[String])
      .formParam("enrolment[0].name", "HMRC-FATCA-ORG".el[String])
      .formParam("enrolment[0].taxIdentifier[0].name", "FATCAID".el[String])
      .formParam("enrolment[0].taxIdentifier[0].value", "5529234567".el[String])
      .formParam("enrolment[0].state", "Activated".el[String])
      .check(status.is(303))
      .check(header("Location".el[String]).is(baseUrl + route).saveAs("LandingPage"))

  val getManageYourCrsAndFatcaFinancialInstitutionUrl: HttpRequestBuilder =
    http("Get Crs and Fatca Fi Url")
      .get("#{LandingPage}")
      .check(status.is(303))

  val getContactDetailsNeededPage: HttpRequestBuilder =
    http("Get Contact details needed page")
      .get(baseUrlRegistration + routeRegistration)
      .check(status.is(303))

  val getReviewContactDetailsPage: HttpRequestBuilder =
    http("Get Review contact details page")
      .get(baseUrlRegistration + provideContactUrl + "/review-contact-details")
      .check(status.is(200))
      .check(css(inputSelectorByName("csrfToken"), "value").saveAs("csrfToken"))

  val postReviewContactDetailsPage: HttpRequestBuilder =
    http("Post Review contact details page")
      .post(baseUrlRegistration + provideContactUrl + "/review-contact-details")
      .formParam("csrfToken", "#{csrfToken}".el[String])
      .formParam("value", "false".el[String])
      .check(status.is(303))
      .check(header("Location".el[String]).saveAs("Name"))

  val getNamePage: HttpRequestBuilder =
    http("Get Provide contact name page")
      .get(baseUrlRegistration + "#{Name}")
      .check(status.is(200))
      .check(css(inputSelectorByName("csrfToken"), "value").saveAs("csrfToken"))

  val postNamePage: HttpRequestBuilder =
    http("Post name page")
      .post(baseUrlRegistration + "#{Name}")
      .formParam("csrfToken", "#{csrfToken}".el[String])
      .formParam("value", "Test team".el[String])
      .check(status.is(303))
      .check(header("Location".el[String]).saveAs("Email"))

  val getEmailPage: HttpRequestBuilder =
    http("Get email page")
      .get(baseUrlRegistration + "#{Email}")
      .check(status.is(200))
      .check(css(inputSelectorByName("csrfToken"), "value").saveAs("csrfToken"))

  val postEmailPage: HttpRequestBuilder =
    http("Post email page")
      .post(baseUrlRegistration + "#{Email}")
      .formParam("csrfToken", "#{csrfToken}".el[String])
      .formParam("value", "testteam@crsandfatca.com".el[String])
      .check(status.is(303))
      .check(header("Location".el[String]).saveAs("HavePhone"))

  val getProvideContactHavePhonePage: HttpRequestBuilder =
    http("Get provide contact have phone page")
      .get(baseUrlRegistration + "#{HavePhone}")
      .check(status.is(200))
      .check(css(inputSelectorByName("csrfToken"), "value").saveAs("csrfToken"))

  val postProvideContactHavePhonePage: HttpRequestBuilder =
    http("Post provide contact have phone page")
      .post(baseUrlRegistration + "#{HavePhone}")
      .formParam("csrfToken", "#{csrfToken}".el[String])
      .formParam("value", "true".el[String])
      .check(status.is(303))
      .check(header("Location".el[String]).saveAs("Phone"))

  val getProvideContactPhonePage: HttpRequestBuilder =
    http("Get provide contact phone page")
      .get(baseUrlRegistration + "#{Phone}")
      .check(status.is(200))
      .check(css(inputSelectorByName("csrfToken"), "value").saveAs("csrfToken"))

  val postProvideContactPhonePage: HttpRequestBuilder =
    http("Post provide contact phone page")
      .post(baseUrlRegistration + "#{Phone}")
      .formParam("csrfToken", "#{csrfToken}".el[String])
      .formParam("value", "07960185741".el[String])
      .check(status.is(303))
      .check(header("Location".el[String]).saveAs("HaveSecondContact"))

  val getProvideContactHaveSecondContactPage: HttpRequestBuilder =
    http("Get provide contact have second contact page")
      .get(baseUrlRegistration + "#{HaveSecondContact}")
      .check(status.is(200))
      .check(css(inputSelectorByName("csrfToken"), "value").saveAs("csrfToken"))

  val postProvideContactHaveSecondContactPage: HttpRequestBuilder =
    http("Post provide contact second contact page")
      .post(baseUrlRegistration + "#{HaveSecondContact}")
      .formParam("csrfToken", "#{csrfToken}".el[String])
      .formParam("value", "true".el[String])
      .check(status.is(303))
      .check(header("Location".el[String]).saveAs("SecondContactName"))

  val getProvideContactHaveSecondContactNamePage: HttpRequestBuilder =
    http("Get provide contact second contact name page")
      .get(baseUrlRegistration + "#{SecondContactName}")
      .check(status.is(200))
      .check(css(inputSelectorByName("csrfToken"), "value").saveAs("csrfToken"))

  val postProvideContactHaveSecondContactNamePage: HttpRequestBuilder =
    http("Post provide contact second contact name page")
      .post(baseUrlRegistration + "#{SecondContactName}")
      .formParam("csrfToken", "#{csrfToken}".el[String])
      .formParam("value", "Test team two".el[String])
      .check(status.is(303))
      .check(header("Location".el[String]).saveAs("SecondContactEmail"))

  val getProvideContactHaveSecondContactEmailPage: HttpRequestBuilder =
    http("Get provide contact second contact email page")
      .get(baseUrlRegistration + "#{SecondContactEmail}")
      .check(status.is(200))
      .check(css(inputSelectorByName("csrfToken"), "value").saveAs("csrfToken"))

  val postProvideContactHaveSecondContactEmailPage: HttpRequestBuilder =
    http("Post provide contact second contact email page")
      .post(baseUrlRegistration + "#{SecondContactEmail}")
      .formParam("csrfToken", "#{csrfToken}".el[String])
      .formParam("value", "testteamtwo@crsandfatca.com".el[String])
      .check(status.is(303))
      .check(header("Location".el[String]).saveAs("SecondContactHavePhone"))

  val getProvideContactSecondContactHavePhonePage: HttpRequestBuilder =
    http("Get provide contact second contact have phone page")
      .get(baseUrlRegistration + "#{SecondContactHavePhone}")
      .check(status.is(200))
      .check(css(inputSelectorByName("csrfToken"), "value").saveAs("csrfToken"))

  val postProvideContactSecondContactHavePhonePage: HttpRequestBuilder =
    http("Post provide contact second contact have phone page")
      .post(baseUrlRegistration + "#{SecondContactHavePhone}")
      .formParam("csrfToken", "#{csrfToken}".el[String])
      .formParam("value", "true".el[String])
      .check(status.is(303))
      .check(header("Location".el[String]).saveAs("SecondContactPhone"))

  val getProvideContactSecondContactPhonePage: HttpRequestBuilder =
    http("Get provide contact second contact phone page")
      .get(baseUrlRegistration + "#{SecondContactPhone}")
      .check(status.is(200))
      .check(css(inputSelectorByName("csrfToken"), "value").saveAs("csrfToken"))

  val postProvideContactSecondContactPhonePage: HttpRequestBuilder =
    http("Post provide contact second contact phone page")
      .post(baseUrlRegistration + "#{SecondContactPhone}")
      .formParam("csrfToken", "#{csrfToken}".el[String])
      .formParam("value", "07985789854".el[String])
      .check(status.is(303))
      .check(header("Location".el[String]).saveAs("CheckAnswers"))

  val getProvideContactCheckAnswersPage: HttpRequestBuilder =
    http("Get provide contact check answers page")
      .get(baseUrlRegistration + "#{CheckAnswers}")
      .check(status.is(200))
      .check(css(inputSelectorByName("csrfToken"), "value").saveAs("csrfToken"))

  val postProvideContactCheckAnswersPage: HttpRequestBuilder =
    http("Post provide contact check answers page")
      .post(baseUrlRegistration + "#{CheckAnswers}")
      .formParam("csrfToken", "#{csrfToken}".el[String])
      .check(status.is(303))
      .check(header("Location".el[String]).saveAs("DetailsUpdated"))

  val getProvideContactDetailsUpdatedPage: HttpRequestBuilder =
    http("Get provide contact details updated page")
      .get(baseUrlRegistration + "#{DetailsUpdated}")
      .check(status.is(200))

}
