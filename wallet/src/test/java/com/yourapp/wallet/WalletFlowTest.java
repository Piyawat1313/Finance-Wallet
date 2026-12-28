package com.yourapp.wallet;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import com.jayway.jsonpath.JsonPath;
import com.yourapp.wallet.entity.User;
import com.yourapp.wallet.entity.Wallet;
import com.yourapp.wallet.repository.UserRepository;
import com.yourapp.wallet.repository.WalletRepository;

@SpringBootTest(properties = "jwt.secret=test-only-secret-not-for-production-1234567890")
@AutoConfigureMockMvc
@ActiveProfiles("test")
public class WalletFlowTest {
    
    @Autowired MockMvc mvc;
    @Autowired UserRepository users;
    @Autowired WalletRepository wallets;


    private void register(String name) throws Exception{
         String body = """
            {"username":"%s","email":"%s@test.com","password":"test1234"}
            """.formatted(name, name);
        mvc.perform(post("/api/auth/register")
                .contentType(MediaType.APPLICATION_JSON).content(body))
            .andExpect(status().isOk());
    }

    private String login(String name) throws Exception{
        String body = """
            {"username":"%s", "password":"test1234"}
            """.formatted(name);
        
            String response = mvc.perform(post("/api/auth/login")
                    .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return  JsonPath.read(response, "$.token");
    }


    private void postWithToken(String url, String token, String body)throws Exception{
        mvc.perform(post(url)
            .header("Authorization", "Bearer " + token)
            .contentType(MediaType.APPLICATION_JSON).content(body))
        .andExpect(status().isOk());
    }


    private Wallet walletOf(String name){
        Long userId = users.findByUsername(name).orElseThrow().getId();
        return  wallets.findByUserId(userId).orElseThrow();
    }


    private void assertBalance(String expected, String name){
        BigDecimal actural = walletOf(name).getBalance();
        assertEquals(0, new BigDecimal(expected).compareTo(actural), 
            name + " มียอด " + actural);
    }


    @Test
    void moneyReachesTheRightPerson() throws Exception{
        // Arrange: ให้เลขผู้ใช้กับเลขกระเป๋าเหลื่อมกัน
        register("a");
        User broken = new User();
        broken.setUsername("broken");
        broken.setEmail("broken@test.com");
        broken.setPasswordHash("x");
        users.save(broken);
        register("b");
        register("c");
        String token = login("a");


        // Act
        postWithToken("/api/wallets/deposit", token, "{\"amount\":1000}");
        postWithToken("/api/wallets/transfer", token, "{\"toWalletId\":%d, \"amount\":300}".formatted(walletOf("c").getId()));


        // Assert
        assertBalance("700", "a");
        assertBalance("0", "b");
        assertBalance("300", "c");
    }

    @Test
    void walletNeedsLogin() throws Exception{
        mvc.perform(get("/api/wallets/me")).andExpect(status().isForbidden());
    }
}
