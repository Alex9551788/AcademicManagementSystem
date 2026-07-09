package com.wan.ems.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.awt.Desktop;
import java.net.URI;

@Component
public class BrowserLauncher {
    private final boolean openBrowser;
    private final int serverPort;

    public BrowserLauncher(
            @Value("${app.browser.open:true}") boolean openBrowser,
            @Value("${server.port:8080}") int serverPort) {
        this.openBrowser = openBrowser;
        this.serverPort = serverPort;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void openLoginPage() {
        if (!openBrowser) {
            return;
        }
        String url = "http://localhost:" + serverPort + "/login";
        try {
            if (System.getProperty("os.name", "").toLowerCase().contains("win")) {
                new ProcessBuilder("explorer.exe", url).start();
                System.out.println("Opened browser: " + url);
                return;
            }
            if (Desktop.isDesktopSupported()) {
                Desktop.getDesktop().browse(new URI(url));
                System.out.println("Opened browser: " + url);
                return;
            }
            System.out.println("Open this URL in your browser: " + url);
        } catch (Exception exception) {
            System.out.println("Open this URL in your browser: " + url);
        }
    }
}
