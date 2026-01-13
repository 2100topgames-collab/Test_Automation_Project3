package core.pages;

import org.openqa.selenium.JavascriptExecutor;
import org.openqa.selenium.WebDriver;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.support.PageFactory;
import org.openqa.selenium.support.ui.WebDriverWait;
import java.time.Duration;

public class BasePage {
    protected WebDriver driver;
    protected WebDriverWait wait;
    protected JavascriptExecutor js;

    public BasePage(WebDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(10));
        this.js = (JavascriptExecutor) driver;
        PageFactory.initElements(driver, this);
    }

    public void handleConsent() {
        try {
            js.executeScript("if(document.getElementById('privacy_pop_up_overlay')){document.getElementById('privacy_pop_up_overlay').remove();}");
            js.executeScript("var p=document.querySelector('.privacy_prompt'); if(p){p.remove();}");
        } catch (Exception e) {}
    }

    /**
     * Highlights element and waits before clicking to simulate human behavior.
     */
    public void clickVisual(WebElement element) {
        handleConsent();
        try {
            js.executeScript("arguments[0].scrollIntoView({block: 'center', inline: 'center'});", element);
            js.executeScript("arguments[0].setAttribute('style', 'border: 3px solid red; background: yellow;');", element);

            // --- NGADALESIMI KETU (2 Sekonda) ---
            Thread.sleep(2000);

            js.executeScript("arguments[0].setAttribute('style', 'border: null;');", element);
            element.click();
        } catch (Exception e) {
            js.executeScript("arguments[0].click();", element);
        }
    }

    /**
     * Highlights element, clears it, and types text slowly.
     */
    public void typeVisual(WebElement element, String text) {
        handleConsent();
        try {
            js.executeScript("arguments[0].scrollIntoView({block: 'center', inline: 'center'});", element);
            js.executeScript("arguments[0].setAttribute('style', 'border: 3px solid blue; background: lightcyan;');", element);

            Thread.sleep(1000); // Pauze para shkrimit

            element.clear();
            element.sendKeys(text);

            // --- NGADALESIMI PAS SHKRIMIT ---
            Thread.sleep(1000);

            js.executeScript("arguments[0].setAttribute('style', 'border: null;');", element);
        } catch (Exception e) {
            element.sendKeys(text);
        }
    }
}