package com.cmis.file.web;

import com.cmis.file.FileServiceApplicationTests;
import org.junit.Test;
import org.springframework.core.io.ClassPathResource;

import java.io.File;
import java.io.IOException;
import java.util.UUID;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;

public class DocumentRuleRestControllerTests extends FileServiceApplicationTests {

    @Test
    public void testUploadFileWorks() throws IOException {
        File imageFile2 = new ClassPathResource("documents/image_3.png", this.getClass().getClassLoader()).getFile();
        String referenceId = UUID.randomUUID().toString();

        given()
                .auth().oauth2(accessToken)
                .queryParam("referenceId", referenceId)
                .multiPart("file", imageFile2)
                .post("/files")
                .then()
                .statusCode(200);

        imageFile2 = new ClassPathResource("documents/image_id.jpeg", this.getClass().getClassLoader()).getFile();
        given()
                .auth().oauth2(accessToken)
                .queryParam("referenceId", referenceId)
                .multiPart("file", imageFile2)
                .post("/files")
                .then()
                .statusCode(200);

        given()
                .auth()
                .oauth2(accessToken)
                .get("/files")
                .then()
                .statusCode(200)
                .body("content.size()", greaterThanOrEqualTo(2));

        given()
                .auth()
                .oauth2(accessToken)
                .get("/files/myFile/{referenceId}", referenceId)
                .then().log().all()
                .statusCode(200)
                .body("content.size()", greaterThanOrEqualTo(2));
    }
}
