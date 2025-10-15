package com.tylin.generator;

import com.baomidou.mybatisplus.annotation.FieldFill;
import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.generator.FastAutoGenerator;
import com.baomidou.mybatisplus.generator.config.OutputFile;
import com.baomidou.mybatisplus.generator.config.rules.NamingStrategy;
import com.baomidou.mybatisplus.generator.engine.FreemarkerTemplateEngine;
import com.baomidou.mybatisplus.generator.fill.Column;

import java.util.Collections;

public class CodeGenerator {
    
    // 数据库配置
    private static final String JDBC_URL = "jdbc:mysql://127.0.0.1:3306/saas?" +
            "useUnicode=true&" +
            "characterEncoding=UTF-8&" +
            "useSSL=true&" + // 启用SSL
            "requireSSL=true&" + // 要求SSL
            "verifyServerCertificate=false&" + // 不验证服务器证书（开发环境）
            "serverTimezone=Asia/Shanghai&" +
            "allowPublicKeyRetrieval=true";
    private static final String JDBC_USERNAME = "root";
    private static final String JDBC_PASSWORD = "root123";
    
    // 项目基础路径
    private static final String PROJECT_PATH = System.getProperty("user.dir");
    
    // 包配置
    private static final String PARENT_PACKAGE = "com.tylin.saas.system";
    private static final String ENTITY_PACKAGE = PARENT_PACKAGE + ".domain.entity";
    private static final String MAPPER_PACKAGE = PARENT_PACKAGE + ".mapper";
    private static final String SERVICE_PACKAGE = PARENT_PACKAGE + ".service";
    private static final String SERVICE_IMPL_PACKAGE = SERVICE_PACKAGE + ".impl";
    private static final String CONTROLLER_PACKAGE = PARENT_PACKAGE + ".controller";
    
    // 输出路径配置
    private static final String XML_PATH = PROJECT_PATH + "/src/main/resources/mapper/";
    private static final String JAVA_PATH = PROJECT_PATH + "/src/main/java/";

    public static void main(String[] args) {
        FastAutoGenerator.create(JDBC_URL, JDBC_USERNAME, JDBC_PASSWORD)
                .globalConfig(builder -> {
                    builder
                            .author("reagan") // 设置作者
                            .enableSwagger() // 开启 swagger 模式
                            .outputDir(JAVA_PATH); // 指定输出目录
                })
                .packageConfig(builder -> {
                    builder
                            .parent(PARENT_PACKAGE) // 设置父包名
                            .entity(ENTITY_PACKAGE) // 设置entity包名
                            .mapper(MAPPER_PACKAGE) // 设置mapper包名
                            .service(SERVICE_PACKAGE) // 设置service包名
                            .serviceImpl(SERVICE_IMPL_PACKAGE) // 设置serviceImpl包名
                            .controller(CONTROLLER_PACKAGE) // 设置controller包名
                            .pathInfo(Collections.singletonMap(OutputFile.xml, XML_PATH)); // 设置mapperXml生成路径
                })
                .strategyConfig(builder -> {
                    builder
                            .addInclude("sys_user", "sys_role", "sys_permission", "sys_user_role", "sys_role_permission") // 设置需要生成的表名
                            .addTablePrefix("sys_") // 设置过滤表前缀
                            
                            // Entity 策略配置
                            .entityBuilder()
                            .enableLombok() // 启用Lombok
                            .enableTableFieldAnnotation() // 启用字段注解
                            .naming(NamingStrategy.underline_to_camel) // 数据库表字段映射到实体的命名策略
                            .columnNaming(NamingStrategy.underline_to_camel)
                            .idType(IdType.AUTO) // 主键策略
                            .addTableFills(new Column("create_time", FieldFill.INSERT)) // 自动填充配置
                            .addTableFills(new Column("update_time", FieldFill.INSERT_UPDATE))
                            .logicDeleteColumnName("is_deleted") // 逻辑删除字段名
                            .versionColumnName("version") // 乐观锁字段名（如果有）
                            
                            // Mapper 策略配置
                            .mapperBuilder()
                            .enableMapperAnnotation() // 启用@Mapper注解
                            .enableBaseResultMap() // 生成基本的resultMap
                            .enableBaseColumnList() // 生成基本的SQL片段
                            
                            // Service 策略配置
                            .serviceBuilder()
                            .formatServiceFileName("%sService") // 服务接口文件名称
                            .formatServiceImplFileName("%sServiceImpl") // 服务实现类文件名称
                            
                            // Controller 策略配置
                            .controllerBuilder()
                            .enableHyphenStyle() // 开启驼峰转连字符
                            .enableRestStyle(); // 开启生成@RestController控制器
                })
                .templateEngine(new FreemarkerTemplateEngine()) // 使用Freemarker引擎模板，默认的是Velocity引擎模板
                .execute();
    }
}