package com.heima.springboot.utils;


import io.jsonwebtoken.Jwt;
import io.jsonwebtoken.JwtBuilder;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

//JWT工具类
public class JWTUtils {

    //密钥
    private static final String jwtToken = "123456MsZlu!@#$$";

    //过期时间(一天)
    private static long time = 1000 * 60 * 60 * 24;

    //生成token
    public static  String createToken(int userId) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId);
        JwtBuilder jwtBuilder = Jwts.builder()
                .signWith(SignatureAlgorithm.HS256, jwtToken)//加密算法HS256,密钥为jwtToken
                .setClaims(claims)//body当中用户的数据,可以有多个，用Map装,保证唯一
                .setIssuedAt(new Date())//设置开始的时间
                .setExpiration(new Date(System.currentTimeMillis() + time));//设置有效期,这里设置为一天
        String token = jwtBuilder.compact();//将所有部分拼接起来
        return token;
    }

    //检查token的合法
    public static Map<String, Object> checkToken(String token) {
        try{
            Jwt parse =Jwts.parser().setSigningKey(jwtToken).parseClaimsJws(token);//给予密钥和token进行解析
            return (Map<String, Object>) parse.getBody();//成功返回Body
        }catch (Exception e){
            e.printStackTrace();//失败则抛异常
        }
        return null;
    }

}
