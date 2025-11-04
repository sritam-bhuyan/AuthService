package com.authservicejune.authservicejune.controller;

import com.authservicejune.authservicejune.dto.APIResponse;
import com.authservicejune.authservicejune.dto.LoginDto;
import com.authservicejune.authservicejune.dto.UserDto;
import com.authservicejune.authservicejune.service.AuthService;
import com.authservicejune.authservicejune.service.JwtService;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/auth")
public class AuthController {

    private AuthService authService;

    private AuthenticationManager authenticationManager;

    private JwtService jwtService;

    public AuthController(AuthService authService, AuthenticationManager authenticationManager, JwtService jwtService) {
        this.authService = authService;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    //http://localhost:8080/api/v1/auth/register

    @PostMapping("/register")
    public ResponseEntity<APIResponse> register(
            @RequestBody UserDto userDto
    ){
        APIResponse<String> response = authService.register(userDto);
        return new ResponseEntity<>(response, HttpStatusCode.valueOf(response.getStatus()));
    }
    @PostMapping("/login")
    public ResponseEntity<APIResponse<String>> loginCheck(@RequestBody LoginDto loginDto){
        APIResponse<String> response = new APIResponse<>();

       try{
           UsernamePasswordAuthenticationToken token
                   = new UsernamePasswordAuthenticationToken(loginDto.getUsername(),loginDto.getPassword());
           Authentication authenticate = authenticationManager.authenticate(token);

           if(authenticate.isAuthenticated()){
               String jwtToken = jwtService.generateToken(
                       loginDto.getUsername(),
                       authenticate.getAuthorities().iterator().next().getAuthority());
               response.setMessage("Login successful");
               response.setStatus(200);
               response.setData(jwtToken);
               return new ResponseEntity<>(response,HttpStatusCode.valueOf(response.getStatus()));
           }
       } catch (Exception e) {
           e.printStackTrace();
       }

        response.setMessage("Failed");
        response.setStatus(401);
        response.setData("Un-Authorized Access");
        return new ResponseEntity<>(response , HttpStatusCode.valueOf(response.getStatus()));
    }



}
