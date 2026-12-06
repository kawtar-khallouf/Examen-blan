package org.sid.inventoryqueryservice.config;

import com.thoughtworks.xstream.XStream;
import org.springframework.context.annotation.*;

@Configuration
public class AxonConfig {

    @Bean
    public XStream xStream() {
        XStream xstream = new XStream();
        xstream.allowTypesByWildcard(new String[]{
            "org.sid.inventorycommandservice.events.**",
            "org.sid.inventorycommandservice.enums.**",
            "org.sid.inventoryqueryservice.**",
            "org.axonframework.**"
        });
        return xstream;
    }
}