package com.rebellag.gateway.tests;

import com.rebellag.gateway.util.Api;
import com.rebellag.gateway.util.Env;
import com.rebellag.gateway.util.TimeAndIds;
import io.restassured.http.ContentType;
import org.testng.Assert;
import org.testng.annotations.*;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;

import static io.restassured.RestAssured.given;

public class FlowSDDTest extends BaseTest {

    private Env env;
    private Api api;

    @Parameters({"envFile"})
    @BeforeClass
    public void setup(@Optional("src/test/resources/uat-sdd.env.json") String envFile) {
        this.env = Env.fromFile(envFile);
        this.api = new Api(env);

        if (env.get("tx_date") == null || env.get("tx_date").isEmpty()) {
            env.set("tx_date", TimeAndIds.utcTxDateYYYYMMDD());
        }
    }

    @Test(priority = 1)
    public void obtainToken() {
        step("Obtain OAuth token");
        String token = api.obtainToken();
        Assert.assertNotNull(token, "access token null");
    }

    @Test(priority = 2)
    public void uploadPain008() throws Exception {
        step("Upload SDD pain.008 to S3 via gateway");

        String token = env.get("access_token");
        Assert.assertNotNull(token, "Token must be set by obtainToken");

        String target = defaultIfBlank(env.get("target"), "DB");
        String pay = defaultIfBlank(env.get("payment_type"), "SDD");
        String iso = defaultIfBlank(env.get("iso_type"), "PAIN008");
        String txDate = env.get("tx_date");

        String fileLeaf = pay + "_" + iso + "_" + TimeAndIds.tsForFilename() + ".xml";
        String s3key = String.format("FromRebellApp/%s/%s/%s/%s/%s", target, pay, iso, txDate, fileLeaf);
        env.set("s3_key", s3key);

        File xml = new File("sample-files/SDD_PAIN008_sample.xml");
        Assert.assertTrue(xml.exists(), "Sample file missing: " + xml.getAbsolutePath());

        var resp = given().filter(allureFilter())
                .baseUri(env.get("base_url"))
                .contentType("application/xml")
                .header("Authorization", "Bearer " + token)
                .header("s3-file-path", s3key)
                .body(Files.readAllBytes(Path.of(xml.toURI())))
                .when()
                .post("/rest/aws/upload")
                .then()
                .statusCode(200)
                .extract().response();

        int code = resp.jsonPath().getInt("code");
        Assert.assertEquals(code, 0, "Upload response code");
        attachResponse(resp);
    }

    @Test(priority = 3, dependsOnMethods = "uploadPain008")
    public void notifySDD() {
        step("Notify file-upload for SDD");

        String token = env.get("access_token");
        String s3key = env.get("s3_key");
        String txDate = env.get("tx_date");

        String uuid = TimeAndIds.uuid();
        String epoch = TimeAndIds.epochMillis();

        var body = String.format(
            "{\"target\":\"DB\",\"type\":\"SDD\",\"isoType\":\"PAIN008\",\"transactionDate\":\"%s\",\"s3fileName\":\"%s\",\"extensionInfo\":{}}",
            txDate, s3key
        );

        var resp = given().filter(allureFilter())
                .baseUri(env.get("base_url"))
                .contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + token)
                .header("x-request-id", uuid)
                .header("x-request-time", epoch)
                .header("x-test-tag", "false")
                .body(body)
                .when()
                .post("/api/notify/file-upload")
                .then()
                .statusCode(200)
                .extract().response();

        int code = resp.jsonPath().getInt("code");
        Assert.assertEquals(code, 0, "Notify response code");
        attachResponse(resp);
    }

    @Test(priority = 4, dependsOnMethods = "notifySDD")
    public void downloadViaPost() {
        step("Download uploaded file via POST");

        String token = env.get("access_token");
        String s3key = env.get("s3_key");

        var body = String.format("{\"s3fileName\":\"%s\"}", s3key);

        var resp = given().filter(allureFilter())
                .baseUri(env.get("base_url"))
                .contentType(ContentType.JSON)
                .header("Authorization", "Bearer " + token)
                .body(body)
                .when()
                .post("/rest/aws/download")
                .then().log().all()
                .statusCode(200)
                .extract().response();

        attachResponse(resp);
    }

    private static String defaultIfBlank(String v, String d) {
        return (v == null || v.isBlank()) ? d : v;
    }
}
