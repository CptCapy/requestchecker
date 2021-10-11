package com.smarthome.requestchecker.config;

import com.smarthome.requestchecker.config.service.DefaultJasyptPropertyService;
import com.ulisesbocchio.jasyptspringboot.annotation.EncryptablePropertySource;
import org.jasypt.encryption.StringEncryptor;
import org.jasypt.encryption.pbe.PooledPBEStringEncryptor;
import org.jasypt.encryption.pbe.config.SimpleStringPBEConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.*;

@Configuration
@Import({DefaultJasyptPropertyService.class})
@PropertySources({
        @PropertySource(value = "classpath:encrypted.properties"),
        @PropertySource(value = "classpath:pbe-config.yml", factory = YamlPropertySourceFactory.class)
})
@EncryptablePropertySource(value = "classpath:encrypted.properties")
public class JasyptConfig {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    @Value("${requestchecker.pbe-config.algorithm}")
    private String algorithm;

    @Value("${requestchecker.pbe-config.iv-generator}")
    private String ivGenerator;

    @Value("${requestchecker.pbe-config.salt-generator}")
    private String saltGenerator;

    @Value("${requestchecker.pbe-config.key-obtention-iterations}")
    private int keyObtentionIterations;

    @Value("${requestchecker.pbe-config.pool-size}")
    private int poolSize;

    @Value("${requestchecker.pbe-config.provider-name}")
    private String providerName;

    @Value("${requestchecker.pbe-config.output-type}")
    private String outputType;

    @Bean
    public StringEncryptor stringEncryptor() {
        logger.info("Creating string encryptor bean");

        // config settings
        SimpleStringPBEConfig config = new SimpleStringPBEConfig();
        config.setAlgorithm(algorithm);
        config.setIvGeneratorClassName(ivGenerator);
        config.setSaltGeneratorClassName(saltGenerator);
        config.setKeyObtentionIterations(keyObtentionIterations);
        config.setPoolSize(poolSize);
        config.setProviderName(providerName);
        config.setStringOutputType(outputType);

        logger.debug("Config Settings [Algorithm: {}, iv: {}, salt: {}, keyobt: {}, pool size: {}, provider: {}, output: {}]",
                algorithm, ivGenerator, saltGenerator, keyObtentionIterations, poolSize, providerName, outputType);

        // set config for encryptor
        PooledPBEStringEncryptor encryptor = new PooledPBEStringEncryptor();
        encryptor.setConfig(config);
        return encryptor;

    }
}
