package com.hssystem.config;

import com.github.xiaoymin.knife4j.spring.extension.OpenApiExtensionResolver;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.util.UriComponentsBuilder;
import springfox.documentation.builders.ApiInfoBuilder;
import springfox.documentation.builders.PathSelectors;
import springfox.documentation.builders.RequestHandlerSelectors;
import springfox.documentation.service.ApiInfo;
import springfox.documentation.service.Contact;
import springfox.documentation.spi.DocumentationType;
import springfox.documentation.spring.web.paths.DefaultPathProvider;
import springfox.documentation.spring.web.paths.Paths;
import springfox.documentation.spring.web.plugins.Docket;
import springfox.documentation.swagger2.annotations.EnableSwagger2;


/**
 * Swagger2的接口配置
 *
 * @author xxxx
 */
@Configuration
@EnableSwagger2
public class SwaggerConfig implements WebMvcConfigurer {

    @Value("${server.servlet.context-path}")
    private String servletContextPath;

    public final OpenApiExtensionResolver openApiExtensionResolver;

    public SwaggerConfig(OpenApiExtensionResolver resolver){
        this.openApiExtensionResolver = resolver;
    }

    /**
     * 创建API
     */
    @Bean
    public Docket createCommonRestApi() {
        return new Docket(DocumentationType.SWAGGER_2)
                .groupName("common")
                // 详细定制
                .apiInfo(apiCommonInfo())
                .pathProvider(new DefaultPathProvider(){
                    // 解决请求接口context-path重复问题记录
                    @Override
                    public String getOperationPath(String operationPath) {
                        operationPath = operationPath.replaceFirst(servletContextPath, "/");
                        UriComponentsBuilder uriComponentsBuilder = UriComponentsBuilder.fromPath("/");
                        return Paths.removeAdjacentForwardSlashes(uriComponentsBuilder.path(operationPath).build().toString());
                    }
                    @Override
                    public String getResourceListingPath(String groupName, String apiDeclaration) {
                        apiDeclaration = super.getResourceListingPath(groupName, apiDeclaration);
                        return apiDeclaration;
                    }
                })
                .select()
//                 指定当前包路径
                .apis(RequestHandlerSelectors.basePackage("com.hssystem.controller.common"))
                //扫描所有
//                .apis(RequestHandlerSelectors.any())
                .paths(PathSelectors.any())
                .build();
    }

    /**
     * 添加摘要信息
     */
    private ApiInfo apiCommonInfo() {
        // 用ApiInfoBuilder进行定制
        return new ApiInfoBuilder()
                .title("common相关接口")
                .description("描述：")
                .contact(new Contact(null, null, null))
                .version("版本号:1.0" )
                .build();
    }


    /**
     * 创建API
     */
    @Bean
    public Docket createMinioRestApi() {
        return new Docket(DocumentationType.SWAGGER_2)
                .groupName("minio")
                // 详细定制
                .apiInfo(apiMinioInfo())
                .pathProvider(new DefaultPathProvider(){
                    // 解决请求接口context-path重复问题记录
                    @Override
                    public String getOperationPath(String operationPath) {
                        operationPath = operationPath.replaceFirst(servletContextPath, "/");
                        UriComponentsBuilder uriComponentsBuilder = UriComponentsBuilder.fromPath("/");
                        return Paths.removeAdjacentForwardSlashes(uriComponentsBuilder.path(operationPath).build().toString());
                    }
                    @Override
                    public String getResourceListingPath(String groupName, String apiDeclaration) {
                        apiDeclaration = super.getResourceListingPath(groupName, apiDeclaration);
                        return apiDeclaration;
                    }
                })
                .select()
//                 指定当前包路径
                .apis(RequestHandlerSelectors.basePackage("com.hssystem.common.minio.controller"))
                //扫描所有
//                .apis(RequestHandlerSelectors.any())
                .paths(PathSelectors.any())
                .build();
    }

    /**
     * 添加摘要信息
     */
    private ApiInfo apiMinioInfo() {
        // 用ApiInfoBuilder进行定制
        return new ApiInfoBuilder()
                .title("minio相关接口")
                .description("描述：")
                .contact(new Contact(null, null, null))
                .version("版本号:1.0" )
                .build();
    }

    /**
     * 创建API
     */
    @Bean
    public Docket createWsRestApi() {
        return new Docket(DocumentationType.SWAGGER_2)
                .groupName("websocket")
                // 详细定制
                .apiInfo(apiWsInfo())
                .pathProvider(new DefaultPathProvider(){
                    // 解决请求接口context-path重复问题记录
                    @Override
                    public String getOperationPath(String operationPath) {
                        operationPath = operationPath.replaceFirst(servletContextPath, "/");
                        UriComponentsBuilder uriComponentsBuilder = UriComponentsBuilder.fromPath("/");
                        return Paths.removeAdjacentForwardSlashes(uriComponentsBuilder.path(operationPath).build().toString());
                    }
                    @Override
                    public String getResourceListingPath(String groupName, String apiDeclaration) {
                        apiDeclaration = super.getResourceListingPath(groupName, apiDeclaration);
                        return apiDeclaration;
                    }
                })
                .select()
//                 指定当前包路径
                .apis(RequestHandlerSelectors.basePackage("com.hssystem.common.ws.controller"))
                //扫描所有
//                .apis(RequestHandlerSelectors.any())
                .paths(PathSelectors.any())
                .build();
    }

    /**
     * 添加摘要信息
     */
    private ApiInfo apiWsInfo() {
        // 用ApiInfoBuilder进行定制
        return new ApiInfoBuilder()
                .title("WebSocket相关接口")
                .description("描述：")
                .contact(new Contact(null, null, null))
                .version("版本号:1.0" )
                .build();
    }

    /**
     * 创建API
     */
    @Bean
    public Docket createSystemRestApi() {
        return new Docket(DocumentationType.SWAGGER_2)
                .groupName("system")
                // 详细定制
                .apiInfo(apiSystemInfo())
                .pathProvider(new DefaultPathProvider(){
                    // 解决请求接口context-path重复问题记录
                    @Override
                    public String getOperationPath(String operationPath) {
                        operationPath = operationPath.replaceFirst(servletContextPath, "/");
                        UriComponentsBuilder uriComponentsBuilder = UriComponentsBuilder.fromPath("/");
                        return Paths.removeAdjacentForwardSlashes(uriComponentsBuilder.path(operationPath).build().toString());
                    }
                    @Override
                    public String getResourceListingPath(String groupName, String apiDeclaration) {
                        apiDeclaration = super.getResourceListingPath(groupName, apiDeclaration);
                        return apiDeclaration;
                    }
                })
                .select()
//                 指定当前包路径
                .apis(RequestHandlerSelectors.basePackage("com.hssystem.controller.system"))
                //扫描所有
//                .apis(RequestHandlerSelectors.any())
                .paths(PathSelectors.any())
                .build();
    }

    /**
     * 添加摘要信息
     */
    private ApiInfo apiSystemInfo() {
        // 用ApiInfoBuilder进行定制
        return new ApiInfoBuilder()
                .title("system相关接口")
                .description("描述：")
                .contact(new Contact(null, null, null))
                .version("版本号:1.0" )
                .build();
    }

    /**
     * 创建API
     */
    @Bean
    public Docket createKafkaRestApi() {
        return new Docket(DocumentationType.SWAGGER_2)
                .groupName("kafka")
                // 详细定制
                .apiInfo(apiKafkaInfo())
                .pathProvider(new DefaultPathProvider(){
                    // 解决请求接口context-path重复问题记录
                    @Override
                    public String getOperationPath(String operationPath) {
                        operationPath = operationPath.replaceFirst(servletContextPath, "/");
                        UriComponentsBuilder uriComponentsBuilder = UriComponentsBuilder.fromPath("/");
                        return Paths.removeAdjacentForwardSlashes(uriComponentsBuilder.path(operationPath).build().toString());
                    }
                    @Override
                    public String getResourceListingPath(String groupName, String apiDeclaration) {
                        apiDeclaration = super.getResourceListingPath(groupName, apiDeclaration);
                        return apiDeclaration;
                    }
                })
                .select()
//                 指定当前包路径
                .apis(RequestHandlerSelectors.basePackage("com.hssystem.common.kafka.controller"))
                //扫描所有
//                .apis(RequestHandlerSelectors.any())
                .paths(PathSelectors.any())
                .build();
    }

    /**
     * 添加摘要信息
     */
    private ApiInfo apiKafkaInfo() {
        // 用ApiInfoBuilder进行定制
        return new ApiInfoBuilder()
                .title("kafka相关接口")
                .description("描述：")
                .contact(new Contact(null, null, null))
                .version("版本号:1.0" )
                .build();
    }

    /**
     * 创建API
     */
    @Bean
    public Docket createSysUserRestApi() {
        return new Docket(DocumentationType.SWAGGER_2)
                .groupName("sys_user")
                // 详细定制
                .apiInfo(sysUserApiInfo())
                .pathProvider(new DefaultPathProvider(){
                    // 解决请求接口context-path重复问题记录
                    @Override
                    public String getOperationPath(String operationPath) {
                        operationPath = operationPath.replaceFirst(servletContextPath, "/");
                        UriComponentsBuilder uriComponentsBuilder = UriComponentsBuilder.fromPath("/");
                        return Paths.removeAdjacentForwardSlashes(uriComponentsBuilder.path(operationPath).build().toString());
                    }
                    @Override
                    public String getResourceListingPath(String groupName, String apiDeclaration) {
                        apiDeclaration = super.getResourceListingPath(groupName, apiDeclaration);
                        return apiDeclaration;
                    }
                })
                .select()

                // 指定当前包路径
                .apis(RequestHandlerSelectors.basePackage("com.hssystem.controller.sysUser"))
                // 扫描所有 .apis(RequestHandlerSelectors.any())
                .paths(PathSelectors.any())
                .build();
    }

    /**
     * 添加摘要信息
     */
    private ApiInfo sysUserApiInfo() {
        // 用ApiInfoBuilder进行定制
        return new ApiInfoBuilder()
                .title("sysUser相关接口")
                .description("描述：")
                .contact(new Contact(null, null, null))
                .version("版本号:1.0" )
                .build();
    }


    /**
     * 创建API
     */
    @Bean
    public Docket createBganRestApi() {
        return new Docket(DocumentationType.SWAGGER_2)
                .groupName("bgan库bgan-attack库")
                // 详细定制
                .apiInfo(bganApiInfo())
                .pathProvider(new DefaultPathProvider(){
                    // 解决请求接口context-path重复问题记录
                    @Override
                    public String getOperationPath(String operationPath) {
                        operationPath = operationPath.replaceFirst(servletContextPath, "/");
                        UriComponentsBuilder uriComponentsBuilder = UriComponentsBuilder.fromPath("/");
                        return Paths.removeAdjacentForwardSlashes(uriComponentsBuilder.path(operationPath).build().toString());
                    }
                    @Override
                    public String getResourceListingPath(String groupName, String apiDeclaration) {
                        apiDeclaration = super.getResourceListingPath(groupName, apiDeclaration);
                        return apiDeclaration;
                    }
                })
                .select()

                // 指定当前包路径
                .apis(RequestHandlerSelectors.basePackage("com.hssystem.controller.bgan"))
                // 扫描所有 .apis(RequestHandlerSelectors.any())
                .paths(PathSelectors.any())
                .build();
    }

    /**
     * 添加摘要信息
     */
    private ApiInfo bganApiInfo() {
        // 用ApiInfoBuilder进行定制
        return new ApiInfoBuilder()
                .title("bgan|bgan-attack相关接口")
                .description("描述：bgan|bgan-attack两个库接口")
                .contact(new Contact(null, null, null))
                .version("版本号:1.0" )
                .build();
    }

}


