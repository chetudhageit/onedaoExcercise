package com.onedao.exercise;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("h2")
class AuthAndProductFlowTest {
    @Autowired MockMvc mvc;

    private static String field(MvcResult r, String name) throws Exception {
        Matcher m = Pattern.compile("\"" + name + "\":\"([^\"]+)\"").matcher(r.getResponse().getContentAsString());
        return m.find() ? m.group(1) : null;
    }

    private String signupAndVerify(String user, String type) throws Exception {
        MvcResult s = mvc.perform(post("/api/auth/signup").contentType("application/json").content("""
                {"username":"%s","email":"%s@test.com","password":"Str0ng@Pass","userType":"%s"}""".formatted(user, user, type)))
                .andExpect(status().isCreated()).andReturn();
        MvcResult v = mvc.perform(post("/api/auth/verify-otp").contentType("application/json")
                .content("{\"username\":\"%s\",\"otp\":\"%s\"}".formatted(user, field(s, "otp"))))
                .andExpect(status().isOk()).andReturn();
        return field(v, "token");
    }

    @Test
    void fullFlow() throws Exception {
        String token = signupAndVerify("alice", "USER");

        mvc.perform(post("/api/auth/login").contentType("application/json")
                .content("{\"username\":\"alice\",\"password\":\"Str0ng@Pass\"}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.token").exists());

        mvc.perform(get("/api/products")).andExpect(status().isUnauthorized());

        mvc.perform(post("/api/products").header("Authorization", "Bearer " + token).contentType("application/json")
                .content("{\"name\":\"Pen\",\"price\":9.99,\"quantity\":5}"))
                .andExpect(status().isCreated()).andExpect(jsonPath("$.createdBy").value("alice"));

        mvc.perform(get("/api/products").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk()).andExpect(jsonPath("$.content[0].name").value("Pen"));

        // only ADMIN may delete
        mvc.perform(delete("/api/products/1").header("Authorization", "Bearer " + token)).andExpect(status().isForbidden());
        String admin = signupAndVerify("bob_admin", "ADMIN");
        mvc.perform(delete("/api/products/1").header("Authorization", "Bearer " + admin)).andExpect(status().isNoContent());

        mvc.perform(get("/api/dashboard").header("Authorization", "Bearer " + token)).andExpect(status().isOk());
    }

    @Test
    void rejectsInvalidSignup() throws Exception {
        mvc.perform(post("/api/auth/signup").contentType("application/json")
                .content("{\"username\":\"x\",\"email\":\"bad\",\"password\":\"weak\",\"userType\":\"USER\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.username").exists())
                .andExpect(jsonPath("$.fieldErrors.email").exists())
                .andExpect(jsonPath("$.fieldErrors.password").exists());
    }

    @Test
    void blocksRestrictedCountry() throws Exception {
        // 5.160.0.1 is an Iranian address; needs internet for the geo lookup
        mvc.perform(post("/api/auth/signup").header("X-Forwarded-For", "5.160.0.1").contentType("application/json")
                .content("{\"username\":\"carol\",\"email\":\"c@test.com\",\"password\":\"Str0ng@Pass\",\"userType\":\"USER\"}"))
                .andExpect(status().is(org.hamcrest.Matchers.anyOf(org.hamcrest.Matchers.is(403), org.hamcrest.Matchers.is(503))));
    }

    @Test
    void loginRequiresVerification() throws Exception {
        mvc.perform(post("/api/auth/signup").contentType("application/json")
                .content("{\"username\":\"dave\",\"email\":\"d@test.com\",\"password\":\"Str0ng@Pass\",\"userType\":\"USER\"}"))
                .andExpect(status().isCreated());
        mvc.perform(post("/api/auth/login").contentType("application/json")
                .content("{\"username\":\"dave\",\"password\":\"Str0ng@Pass\"}"))
                .andExpect(status().isForbidden());
    }
}
