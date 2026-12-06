package org.sid.orderqueryservice.config;

import com.thoughtworks.xstream.XStream;
import org.springframework.context.annotation.*;

@Configuration
public class AxonConfig {

    @Bean
    public XStream xStream() {
        XStream xstream = new XStream();

        xstream.allowTypesByWildcard(new String[]{
            "org.sid.ordercommandservice.**",
            "org.sid.orderqueryservice.**",
            "org.axonframework.**"
        });

        return xstream;
    }
}