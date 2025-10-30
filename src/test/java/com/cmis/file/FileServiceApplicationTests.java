package com.cmis.file;

import io.restassured.RestAssured;
import io.restassured.module.mockmvc.RestAssuredMockMvc;
import org.junit.Before;
import org.junit.FixMethodOrder;
import org.junit.runner.RunWith;
import org.junit.runners.MethodSorters;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.junit4.SpringRunner;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.io.IOException;

@RunWith(SpringRunner.class)
@ContextConfiguration
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@FixMethodOrder(MethodSorters.NAME_ASCENDING)
@TestPropertySource(properties = {
        "security.oauth2.introspection-uri=http://localhost:8081/oauth2/introspect"
})
public abstract class FileServiceApplicationTests {

    public String accessToken = "eyJraWQiOiI1Mjc2Mzk0ZC1hZDc0LTQ4YTUtYjkxZS00MmRlOTk0ZjY4MWYiLCJhbGciOiJSUzI1NiJ9.eyJzdWIiOiJicm93c2VyLWNsaWVudCIsImF1ZCI6ImJyb3dzZXItY2xpZW50IiwibmJmIjoxNzYxODA0MDQ5LCJzY29wZSI6Im9wZW5pZCBwcm9maWxlIiwiaXNzIjoiaHR0cDovL2xvY2FsaG9zdDo4MDgxIiwidXNlclB1YmxpY0lkIjoiMzMwZDVjY2EtMDgyZi00M2VhLTkwMWYtZDI5YzhkYmZlYjAxIiwiZXhwIjoxNzYxODkwNDQ5LCJpYXQiOjE3NjE4MDQwNDksImp0aSI6IjVkMzNkZTJjLTAwNjQtNDljMS1iOWI1LWY1NDJiYWNhY2M2MiIsImF1dGhvcml0aWVzIjpbIlJFQURfVVNFUlMiLCJWSUVXX0ZJTEUiLCJDUkVBVEVfVVNFUiIsIkRFTEVURV9VU0VSIiwiQ1JFQVRFX1BST0RVQ1QiLCJVUERBVEVfVVNFUiIsIlJFQURfUFJPRFVDVFMiLCJSRUFEX0xJS0VTIiwiUkVBRF9GSUxFUyIsIlVQTE9BRF9GSUxFIiwiVVBEQVRFX1BST0RVQ1QiLCJERUxFVEVfUFJPRFVDVCIsIkNSRUFURV9MSUtFIl0sInVzZXJuYW1lIjoidGVzdGluZ0B5b3BtYWlsLmNvbSJ9.DXY_Dq1fxTHtJ9boHvsI0pfrIdW1QtGvAj_MfRXF8lM3oMUVNYAMt5oPAeivInO38hkF6xXlPTUyyCxqkzt1dp-OVQ_tcwHnWjbXupluGNmjiH2LdcNvqYrjScVBCH3JmxLzLZwnvJw5rT6J7QfYlX7s8nzxdzjTssKTZzlaAyc3lRpkAnzIGKdv2YIN2sKJlTX1JWw6cSM561MSYfIUAgNi8HAdy_yWmq84E-sS89V4o90EPfqjpGJVcGn6_BvOrExm4c5QOyTdnyy0PyTmd2En98rQsXXu6etE68fwd4H-3SuURzaPDHk7HZZb3MfzfvbfNxYEyNAtj3Dl4Y8YMA";

    @Value("${local.server.port}")
    public int port;

    @Autowired
    private WebApplicationContext context;

    public MockMvc mvc;

    @Before
    public void setUpGlobal() throws IOException {
        RestAssuredMockMvc.enableLoggingOfRequestAndResponseIfValidationFails();
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
        RestAssured.port = port;

        mvc = MockMvcBuilders
                .webAppContextSetup(context)
//				.apply(SecurityMockMvcConfigurers.springSecurity())
                .build();
    }

}