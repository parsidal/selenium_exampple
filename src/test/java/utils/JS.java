package utils;

import org.openqa.selenium.*;

import java.util.Map;

public class JS {
    private final WebDriver driver;
    private final JavascriptExecutor js;

    public JS(WebDriver driver) {
        this.driver = driver;
        this.js = (JavascriptExecutor) driver;
    }

    // اجرای عمومی
    public Object exec(String script, Object... args) {
        return js.executeScript(script, args);
    }

    // readyState
    public String readyState() {
        return (String) exec("return document.readyState");
    }

    // title/url
    public String title() {
        return (String) exec("return document.title");
    }

    public String url() {
        return (String) exec("return window.location.href");
    }

    // scroll
    public void scrollToTop() {
        exec("window.scrollTo(0, 0);");
    }

    public void scrollToBottom() {
        exec("window.scrollTo(0, document.body.scrollHeight);");
    }

    public void scrollBy(int x, int y) {
        exec("window.scrollBy(arguments[0], arguments[1]);", x, y);
    }

    public long scrollY() {
        // pageYOffset در JS عدد است، در Selenium معمولاً Long برمی‌گردد
        Object val = exec("return window.pageYOffset;");
        return (val instanceof Number n) ? n.longValue() : 0L;
    }

    public void scrollIntoView(WebElement el) {
        exec("arguments[0].scrollIntoView({block:'center'});", el);
    }

    // click
    public void click(WebElement el) {
        exec("arguments[0].click();", el);
    }

    public void clickCss(String css) {
        exec("document.querySelector(arguments[0]).click();", css);
    }

    // value setters (برای React-like)
    public void setValueInputEvent(WebElement el, String value) {
        exec("""
            arguments[0].value = arguments[1];
            arguments[0].dispatchEvent(new Event('input', { bubbles: true }));
        """, el, value);
    }

    public void setValueChangeEvent(WebElement el, String value) {
        exec("""
            arguments[0].value = arguments[1];
            arguments[0].dispatchEvent(new Event('change', { bubbles: true }));
        """, el, value);
    }

    // attributes
    public String getAttr(WebElement el, String name) {
        Object v = exec("return arguments[0].getAttribute(arguments[1]);", el, name);
        return v == null ? null : v.toString();
    }

    public void setAttr(WebElement el, String name, String value) {
        exec("arguments[0].setAttribute(arguments[1], arguments[2]);", el, name, value);
    }

    public void removeAttr(WebElement el, String name) {
        exec("arguments[0].removeAttribute(arguments[1]);", el, name);
    }

    // existence check (no exception)
    public boolean existsCss(String css) {
        Object v = exec("return document.querySelector(arguments[0]) !== null;", css);
        return v instanceof Boolean b && b;
    }

    // bounding rect
    @SuppressWarnings("unchecked")
    public Map<String, Number> rect(WebElement el) {
        return (Map<String, Number>) exec("""
            const r = arguments[0].getBoundingClientRect();
            return {x:r.x, y:r.y, w:r.width, h:r.height};
        """, el);
    }

    // focus/highlight
    public void focus(WebElement el) {
        exec("arguments[0].focus();", el);
    }

    public void highlight(WebElement el) {
        exec("arguments[0].style.outline='3px solid red';", el);
    }

    // storage
    public void localSet(String key, String value) {
        exec("localStorage.setItem(arguments[0], arguments[1]);", key, value);
    }

    public String localGet(String key) {
        Object v = exec("return localStorage.getItem(arguments[0]);", key);
        return v == null ? null : v.toString();
    }

    public void sessionSet(String key, String value) {
        exec("sessionStorage.setItem(arguments[0], arguments[1]);", key, value);
    }

    public String sessionGet(String key) {
        Object v = exec("return sessionStorage.getItem(arguments[0]);", key);
        return v == null ? null : v.toString();
    }

    // remove element if exists
    public void removeIfExistsCss(String css) {
        exec("""
          const el = document.querySelector(arguments[0]);
          if (el) el.remove();
        """, css);
    }
}
