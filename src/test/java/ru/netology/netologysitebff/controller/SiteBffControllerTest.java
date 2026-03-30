package ru.netology.netologysitebff.controller;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.client.RestClient;
import ru.netology.netologysitebff.client.OrderServiceClient;
import ru.netology.netologysitebff.client.UserServiceClient;
import ru.netology.netologysitebff.service.UserProfileService;

import static org.springframework.http.HttpMethod.GET;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = SiteBffController.class)
@Import({
        ApiExceptionHandler.class,
        OrderServiceClient.class,
        SiteBffControllerTest.RestClientTestConfiguration.class,
        UserProfileService.class,
        UserServiceClient.class
})
class SiteBffControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    @Qualifier("userServiceMockServer")
    private MockRestServiceServer userServiceServer;

    @Autowired
    @Qualifier("orderServiceMockServer")
    private MockRestServiceServer orderServiceServer;

    @AfterEach
    void tearDown() {
        userServiceServer.verify();
        orderServiceServer.verify();
        userServiceServer.reset();
        orderServiceServer.reset();
    }

    @Test
    void shouldAggregateUserAndOrders() throws Exception {
        userServiceServer.expect(requestTo("http://user-service.test/api/users/1"))
                .andExpect(method(GET))
                .andRespond(withSuccess("""
                        {
                          "id": 1,
                          "fullName": "Ivan Ivanov",
                          "deliveryAddress": "Moscow, Tverskaya 1",
                          "phoneNumber": "+79991234567",
                          "email": "ivan@example.com"
                        }
                        """, MediaType.APPLICATION_JSON));

        orderServiceServer.expect(requestTo("http://order-service.test/api/orders/by-user/1"))
                .andExpect(method(GET))
                .andRespond(withSuccess("""
                        [
                          {
                            "id": 101,
                            "userId": 1,
                            "totalAmount": 1250.50,
                            "currency": "RUB",
                            "items": [
                              {
                                "id": 1001,
                                "productName": "Tea",
                                "quantity": 2
                              },
                              {
                                "id": 1002,
                                "productName": "Cake",
                                "quantity": 1
                              }
                            ]
                          }
                        ]
                        """, MediaType.APPLICATION_JSON));

        mockMvc.perform(get("/api/site-bff/user/{userId}", 1L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user.id").value(1))
                .andExpect(jsonPath("$.user.fullName").value("Ivan Ivanov"))
                .andExpect(jsonPath("$.orders[0].id").value(101))
                .andExpect(jsonPath("$.orders[0].totalAmount").value(1250.50))
                .andExpect(jsonPath("$.orders[0].items[0].productName").value("Tea"))
                .andExpect(jsonPath("$.orders[0].items[1].quantity").value(1));
    }

    @Test
    void shouldReturnUserWithEmptyOrdersWhenOrderListIsEmpty() throws Exception {
        userServiceServer.expect(requestTo("http://user-service.test/api/users/2"))
                .andExpect(method(GET))
                .andRespond(withSuccess("""
                        {
                          "id": 2,
                          "fullName": "Petr Petrov",
                          "deliveryAddress": "Saint Petersburg, Nevsky 10",
                          "phoneNumber": "+79997654321",
                          "email": "petr@example.com"
                        }
                        """, MediaType.APPLICATION_JSON));

        orderServiceServer.expect(requestTo("http://order-service.test/api/orders/by-user/2"))
                .andExpect(method(GET))
                .andRespond(withSuccess("[]", MediaType.APPLICATION_JSON));

        mockMvc.perform(get("/api/site-bff/user/{userId}", 2L))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.user.id").value(2))
                .andExpect(jsonPath("$.orders").isArray())
                .andExpect(jsonPath("$.orders").isEmpty());
    }

    @Test
    void shouldReturnNotFoundWhenUserDoesNotExist() throws Exception {
        userServiceServer.expect(requestTo("http://user-service.test/api/users/999"))
                .andExpect(method(GET))
                .andRespond(withStatus(org.springframework.http.HttpStatus.NOT_FOUND));

        mockMvc.perform(get("/api/site-bff/user/{userId}", 999L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("User not found"))
                .andExpect(jsonPath("$.detail").value("User with id=999 was not found"));
    }

    @TestConfiguration
    static class RestClientTestConfiguration {

        @Bean("userServiceRestClientBuilder")
        RestClient.Builder userServiceRestClientBuilder() {
            return RestClient.builder();
        }

        @Bean("orderServiceRestClientBuilder")
        RestClient.Builder orderServiceRestClientBuilder() {
            return RestClient.builder();
        }

        @Bean("userServiceMockServer")
        MockRestServiceServer userServiceMockServer(
                @Qualifier("userServiceRestClientBuilder") RestClient.Builder builder
        ) {
            return MockRestServiceServer.bindTo(builder).build();
        }

        @Bean("orderServiceMockServer")
        MockRestServiceServer orderServiceMockServer(
                @Qualifier("orderServiceRestClientBuilder") RestClient.Builder builder
        ) {
            return MockRestServiceServer.bindTo(builder).build();
        }

        @Bean
        RestClient userServiceRestClient(
                @Qualifier("userServiceRestClientBuilder") RestClient.Builder builder,
                @Qualifier("userServiceMockServer") MockRestServiceServer ignored
        ) {
            return builder.baseUrl("http://user-service.test").build();
        }

        @Bean
        RestClient orderServiceRestClient(
                @Qualifier("orderServiceRestClientBuilder") RestClient.Builder builder,
                @Qualifier("orderServiceMockServer") MockRestServiceServer ignored
        ) {
            return builder.baseUrl("http://order-service.test").build();
        }
    }
}
