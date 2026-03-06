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

    public String accessToken = "eyJraWQiOiJlZDA5Zjc5Yy0wMGIzLTQ2ZDAtOGE4ZC01MjZlNTg1YzU0YTMiLCJhbGciOiJSUzI1NiJ9.eyJzdWIiOiJicm93c2VyLWNsaWVudCIsImF1ZCI6ImJyb3dzZXItY2xpZW50IiwibmJmIjoxNzcxODYyNjI0LCJzY29wZSI6Im9wZW5pZCBwcm9maWxlIiwiaXNzIjoiaHR0cDovL2xvY2FsaG9zdDo4MDgxIiwidXNlclB1YmxpY0lkIjoiMzMwZDVjY2EtMDgyZi00M2VhLTkwMWYtZDI5YzhkYmZlYjAxIiwiZXhwIjoxNzcxOTQ5MDI0LCJpYXQiOjE3NzE4NjI2MjQsImp0aSI6IjMwY2NhYjQ3LTJhMGYtNDgyMi05NzlhLWY3MDlkY2IzMmU5YSIsImF1dGhvcml0aWVzIjpbIlJFQURfVVNFUlMiLCJWSUVXX0ZJTEUiLCJDUkVBVEVfVVNFUiIsIkRFTEVURV9VU0VSIiwiQ1JFQVRFX1BST0RVQ1QiLCJVUERBVEVfVVNFUiIsIlJFQURfUFJPRFVDVFMiLCJSRUFEX0xJS0VTIiwiUkVBRF9GSUxFUyIsIlVQTE9BRF9GSUxFIiwiVVBEQVRFX1BST0RVQ1QiLCJERUxFVEVfUFJPRFVDVCIsIkNSRUFURV9MSUtFIl0sInVzZXJuYW1lIjoidGVzdGluZ0B5b3BtYWlsLmNvbSJ9.TklKmDllbgBAuUhKeoF3FIHSDm1ZG0tWrGtrHkTwfd1WoZuPIY0Q54Kzc4-XBgoTHjWdSj8lGNp_0bxykwzgeLaqlkrlpSklr94IEFj6SFs_kuVg_wD4slBEKDS-e3cH-_wRKyNQZTrzXdgtdjvL6o4ZaPqSqj4dSHmt732vYfrZioub1BoCkyp96qqoido7wEKj9sZQnwYBZlUqATp3P8O-hAZhluEN89A_OLqEiOE6kKTUTXiBVd_eLiekoC2iQpRfarwdU2KnfOOgP3_e49RlnC4EeI-qmxLr1YbYxxOHIeUVJSaP2cX62ApUUf0dZVdWY5uaksrS94ECGl5PPg";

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