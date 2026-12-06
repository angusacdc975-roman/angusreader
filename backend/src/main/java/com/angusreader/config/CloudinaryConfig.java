package com.angusreader.config;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CloudinaryConfig {

    @Bean
    public Cloudinary cloudinary(AppProperties props) {
        AppProperties.Cloudinary c = props.cloudinary();
        return new Cloudinary(ObjectUtils.asMap(
                "cloud_name", c.cloudName(),
                "api_key", c.apiKey(),
                "api_secret", c.apiSecret(),
                "secure", true));
    }
}
