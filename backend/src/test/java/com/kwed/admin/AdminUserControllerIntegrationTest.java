// package com.kwed.admin;

// import com.kwed.security.JwtService;
// import com.kwed.user.User;
// import com.kwed.user.UserService;

// import org.junit.jupiter.api.BeforeEach;
// import org.junit.jupiter.api.Test;
// import org.junit.jupiter.api.extension.ExtendWith;
// import org.mockito.junit.jupiter.MockitoExtension;
// import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
// import org.springframework.boot.test.context.SpringBootTest;
// import org.springframework.boot.test.mock.mockito.MockBean;
// import org.springframework.http.MediaType;
// import org.springframework.security.crypto.password.PasswordEncoder;
// import org.springframework.test.context.ActiveProfiles;
// import org.springframework.test.web.servlet.MockMvc;

// import org.springframework.security.test.context.support.WithMockUser;

// import static org.mockito.ArgumentMatchers.any;
// import static org.mockito.ArgumentMatchers.anyString;
// import static org.mockito.Mockito.when;
// import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
// import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

// @SpringBootTest
// @AutoConfigureMockMvc(addFilters = false)
// @ExtendWith(MockitoExtension.class)
// @ActiveProfiles("test")
// class AdminUserControllerIntegrationTest {

//     @Autowired
//     private MockMvc mockMvc;

//     @MockBean
//     private UserService userService;

//     @Autowired
//     private PasswordEncoder passwordEncoder;

//     @Autowired
//     private JwtService jwtService;

//     private String adminToken;
//     private String userToken;
//     private User admin;
//     private User regularUser;

//     @BeforeEach
//     void setUp() {
//         admin = new User();
//         admin.setId(1L);
//         admin.setName("Admin User");
//         admin.setEmail("admin@test.com");
//         admin.setPhone("+1234567890");
//         admin.setPasswordHash(passwordEncoder.encode("admin123"));
//         admin.setRole("ADMIN");
        
//         adminToken = jwtService.generateToken(admin.getEmail());

//         regularUser = new User();
//         regularUser.setId(2L);
//         regularUser.setName("Regular User");
//         regularUser.setEmail("user@test.com");
//         regularUser.setPhone("+1234567891");
//         regularUser.setPasswordHash(passwordEncoder.encode("user123"));
//         regularUser.setRole("USER");
        
//         userToken = jwtService.generateToken(regularUser.getEmail());
        
//         when(userService.getCurrentUser()).thenReturn(admin);
//     }

//     @Test
//     @WithMockUser(username="admin", roles={"ADMIN"})
//     void createUser_AdminSuccess() throws Exception {
//         String requestBody = """
//                 {
//                     "name": "New User",
//                     "email": "newuser@test.com",
//                     "phone": "+1234567892",
//                     "password": "password123",
//                     "role": "USER"
//                 }
//                 """;

//         User newUser = new User();
//         newUser.setId(3L);
//         newUser.setName("New User");
//         newUser.setEmail("newuser@test.com");
//         newUser.setPhone("+1234567892");
//         newUser.setPasswordHash(passwordEncoder.encode("password123"));
//         newUser.setRole("USER");

//         when(userService.createUser("New User", "newuser@test.com", "+1234567892", "password123", "USER")).thenReturn(newUser);

//         mockMvc.perform(post("/api/users")
//                         .header("Authorization", "Bearer " + adminToken)
//                         .contentType(MediaType.APPLICATION_JSON)
//                         .content(requestBody))
//                 .andExpect(status().isOk())
//                 .andExpect(jsonPath("$.id").exists())
//                 .andExpect(jsonPath("$.name").value("New User"))
//                 .andExpect(jsonPath("$.email").value("newuser@test.com"))
//                 .andExpect(jsonPath("$.passwordHash").doesNotExist())
//                 .andExpect(jsonPath("$.phone").value("+1234567892"))
//                 .andExpect(jsonPath("$.role").value("USER"));
//     }

//     @Test
//     @WithMockUser(username="user", roles={"USER"})
//     void createUser_NonAdminRejected() throws Exception {
//         when(userService.getCurrentUser()).thenReturn(regularUser);

//         String requestBody = """
//                 {
//                     "name": "Another User",
//                     "email": "another@test.com",
//                     "phone": "+1234567893",
//                     "password": "password123",
//                     "role": "USER"
//                 }
//                 """;

//         mockMvc.perform(post("/api/users")
//                         .header("Authorization", "Bearer " + userToken)
//                         .contentType(MediaType.APPLICATION_JSON)
//                         .content(requestBody))
//                 .andExpect(status().isForbidden());
//     }

//     @Test
//     @WithMockUser(username="user", roles={"USER"})
//     void createUser_Unauthenticated_Rejected() throws Exception {
//         when(userService.getCurrentUser()).thenReturn(null);
        
//         String requestBody = """
//                 {
//                     "name": "Unauthenticated User",
//                     "email": "unauth@test.com",
//                     "phone": "+1234567894",
//                     "password": "password123",
//                     "role": "USER"
//                 }
//                 """;

//         mockMvc.perform(post("/api/users")
//                         .contentType(MediaType.APPLICATION_JSON)
//                         .content(requestBody))
//                 .andExpect(status().isUnauthorized());
//     }

//     @Test
//     @WithMockUser(username="admin", roles={"ADMIN"})
//     void createUser_DuplicateEmail_ReturnsError() throws Exception {
//         when(userService.getCurrentUser()).thenReturn(admin);
        
//         when(userService.createUser(anyString(), anyString(), anyString(), anyString(), anyString())).thenThrow(new IllegalArgumentException("Email already in use"));
        
//         String requestBody = """
//                 {
//                     "name": "Duplicate User",
//                     "email": "existing@test.com",
//                     "phone": "+1234567896",
//                     "password": "password123",
//                     "role": "USER"
//                 }
//                 """;

//         mockMvc.perform(post("/api/users")
//                         .header("Authorization", "Bearer " + adminToken)
//                         .contentType(MediaType.APPLICATION_JSON)
//                         .content(requestBody))
//                 .andExpect(status().isBadRequest())
//                 .andExpect(jsonPath("$.error").value("Email already in use"));
//     }
// }

