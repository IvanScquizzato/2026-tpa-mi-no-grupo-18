package ar.edu.utn.frba.dds.common.logging;

import ch.qos.logback.classic.spi.ILoggingEvent;
import com.github.loki4j.logback.Loki4jAppender;

public class ConditionalLoki4jAppender extends Loki4jAppender {
    private String lokiUrl;

    public void setLokiUrl(String lokiUrl) {
        this.lokiUrl = lokiUrl;
    }

    private boolean isEnabled() {
        return lokiUrl != null && !lokiUrl.isBlank() && !lokiUrl.endsWith("_IS_UNDEFINED");
    }

    @Override
    public void start() {
        if (!isEnabled()) {
            return;
        }
        super.start();
    }

    @Override
    public void doAppend(ILoggingEvent event) {
        if (!isEnabled()) {
            return;
        }
        super.doAppend(event);
    }
}
