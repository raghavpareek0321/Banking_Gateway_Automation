package com.rebellag.gateway.tests;

import io.qameta.allure.Step;
import io.qameta.allure.Attachment;
import io.qameta.allure.restassured.AllureRestAssured;
import io.restassured.filter.Filter;
import io.restassured.response.Response;

public class BaseTest {
    protected Filter allureFilter() {
        // Attaches request/response to Allure automatically
        return new AllureRestAssured();
    }

    @Attachment(value = "Response body", type = "text/plain")
    protected String attachResponse(Response response) {
        try {
            return response.asPrettyString();
        } catch (Exception e) {
            return response.asString();
        }
    }

    @Step("{message}")
    protected void step(String message) {
        // Step marker for readable reports
    }
}
