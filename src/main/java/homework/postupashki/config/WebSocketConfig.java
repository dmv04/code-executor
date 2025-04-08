package homework.postupashki.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

import homework.postupashki.handler.CodeExecutionHandler;

@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {

    private final CodeExecutionHandler codeExecutionHandler;

    public WebSocketConfig(CodeExecutionHandler codeExecutionHandler) {
        this.codeExecutionHandler = codeExecutionHandler;
    }

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(codeExecutionHandler, "/ws/code-result").setAllowedOrigins("*");
    }
}