package com.longlong.mybackend.filter;


import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import javax.servlet.*;
import javax.servlet.annotation.WebFilter;
import java.io.IOException;

/**
 * 过滤器
 * 接口耗时统计
 *
 * @author longlong
 * @date 2025/5/12
 */
@WebFilter("/*")
@Component
@Slf4j
public class CostFilter implements Filter {
    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain) throws IOException, ServletException {
        long startTime = System.currentTimeMillis();
        log.info("filter start");
        chain.doFilter(req, res);
        log.info("filter end , cost: " + (System.currentTimeMillis() - startTime) + "ms");
    }
}
