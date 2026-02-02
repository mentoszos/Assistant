package pri.mentos.campus;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

/**
 * Campus-Oracle 校园数字孪生助理 后端入口。
 * 技术栈：Spring Boot 3.3.x / Java 17 / Spring AI / MyBatis-Plus / PostgreSQL + PgVector。
 */
@SpringBootApplication
@EnableScheduling
@MapperScan("pri.mentos.campus.mapper")
public class CampusOracleApplication {

    public static void main(String[] args) {
        SpringApplication.run(CampusOracleApplication.class, args);
    }
}
