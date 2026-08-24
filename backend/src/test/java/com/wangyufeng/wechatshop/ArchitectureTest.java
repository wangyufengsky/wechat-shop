package com.wangyufeng.wechatshop;

import static com.tngtech.archunit.lang.syntax.ArchRuleDefinition.noClasses;
import static com.tngtech.archunit.library.dependencies.SlicesRuleDefinition.slices;

import com.tngtech.archunit.junit.AnalyzeClasses;
import com.tngtech.archunit.junit.ArchTest;
import com.tngtech.archunit.lang.ArchRule;

@AnalyzeClasses(packages = "com.wangyufeng.wechatshop")
class ArchitectureTest {

    @ArchTest
    static final ArchRule domain_is_framework_independent = noClasses()
            .that()
            .resideInAPackage("..domain..")
            .should()
            .dependOnClassesThat()
            .resideInAnyPackage(
                    "org.springframework.web..",
                    "org.springframework.data.redis..",
                    "org.mybatis..",
                    "com.wechat.pay..",
                    "com.qcloud..",
                    "com.aliyun..",
                    "..infrastructure..")
            .allowEmptyShould(true);

    @ArchTest
    static final ArchRule api_does_not_access_infrastructure = noClasses()
            .that()
            .resideInAPackage("..api..")
            .should()
            .dependOnClassesThat()
            .resideInAnyPackage("..infrastructure..", "..mapper..")
            .allowEmptyShould(true);

    @ArchTest
    static final ArchRule modules_are_free_of_cycles = slices()
            .matching("com.wangyufeng.wechatshop.(*)..")
            .should()
            .beFreeOfCycles();
}
