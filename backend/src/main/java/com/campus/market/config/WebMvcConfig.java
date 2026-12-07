package com.campus.market.config;

import com.campus.market.util.JwtUtil;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

/**
 * Web 配置：JWT 拦截器 + 图片静态资源映射 + CORS
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    private final JwtUtil jwtUtil;

    @Value("${file.upload-dir:./uploads}")
    private String uploadDir;

    public WebMvcConfig(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    /** JWT 登录拦截：校验 Authorization，解析出的用户id放入请求属性 */
    private final HandlerInterceptor jwtInterceptor = new HandlerInterceptor() {
        @Override
        public boolean preHandle(HttpServletRequest req, HttpServletResponse resp, Object handler)
                throws Exception {
            // 未登录也可浏览在售物品与详情（userId 属性为 null，仅检索/详情使用）
            String uri = req.getRequestURI();
            boolean browse = "GET".equals(req.getMethod())
                    && (uri.equals("/api/item/search") || uri.matches("/api/item/\\d+"));
            if (browse) return true;
            String token = req.getHeader("Authorization");
            if (token != null && token.startsWith("Bearer ")) {
                try {
                    Long uid = jwtUtil.parseUserId(token.substring(7));
                    req.setAttribute("userId", uid);
                    return true;
                } catch (Exception ignored) { }
            }
            resp.setStatus(401);
            resp.setContentType("application/json;charset=utf-8");
            resp.getWriter().write("{\"code\":401,\"msg\":\"未登录或登录已过期\"}");
            return false;
        }
    };

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(jwtInterceptor)
                .addPathPatterns("/api/**")
                .excludePathPatterns("/api/user/login", "/api/user/register", "/api/category/list");
    }

    /** 上传图片通过 /uploads/** 访问 */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations("file:" + new java.io.File(uploadDir).getAbsolutePath() + "/");
    }

    /** 允许管理页/本地调试跨域 */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOriginPatterns("*")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*");
    }
}
