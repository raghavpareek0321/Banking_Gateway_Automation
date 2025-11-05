package com.rebellag.gateway.util;

import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;

import static io.restassured.RestAssured.given;

public class Api {
    private final Env env;

    public Api(Env env) { this.env = env; }

    public RequestSpecification spec() {
        return new RequestSpecBuilder()
                .setBaseUri(env.get("base_url"))
                .addHeader("Accept", "*/*")
                .build();
    }

    public String obtainToken() {
        String basic = env.get("basic_token");
        var resp = given()
                .spec(spec())
                .contentType("application/x-www-form-urlencoded")
                .header("Authorization", "Basic " + basic)
                .formParam("grant_type", "client_credentials")
                .post("/api/oauth/token")
                .then()
                .statusCode(200)
                .extract().response();

        int code = resp.jsonPath().getInt("code");
        if (code != 0) throw new AssertionError("Token response code != 0, got " + code);
        String token = resp.jsonPath().getString("content.access_token");
        env.set("access_token", token);
        return token;
    }
}
