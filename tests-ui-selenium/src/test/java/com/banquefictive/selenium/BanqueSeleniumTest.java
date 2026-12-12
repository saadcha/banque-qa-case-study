package com.banquefictive.selenium;

import static org.junit.jupiter.api.Assertions.*;
import java.nio.file.*;
import java.time.Duration;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.*;
import org.openqa.selenium.*;
import org.openqa.selenium.chrome.*;
import org.openqa.selenium.support.ui.*;

class BanqueSeleniumTest {
 WebDriver browser; WebDriverWait wait;
 @RegisterExtension final AfterTestExecutionCallback capture=ctx->{
  if(ctx.getExecutionException().isPresent() && browser instanceof TakesScreenshot camera){
   try{Path dir=Path.of("target","screenshots");Files.createDirectories(dir);
    Files.write(dir.resolve(ctx.getRequiredTestMethod().getName()+".png"),camera.getScreenshotAs(OutputType.BYTES));
   }catch(Exception e){System.err.println("Capture indisponible: "+e.getMessage());}
  }
 };
 @BeforeEach void ouvrir(){
  String driver=System.getenv("CHROMEDRIVER_PATH");if(driver!=null&&!driver.isBlank())System.setProperty("webdriver.chrome.driver",driver);
  var options=new ChromeOptions();options.addArguments("--headless=new","--no-sandbox","--disable-dev-shm-usage","--window-size=1440,1000");
  String binary=System.getenv("CHROME_BINARY");if(binary!=null&&!binary.isBlank())options.setBinary(binary);
  browser=new ChromeDriver(options);wait=new WebDriverWait(browser,Duration.ofSeconds(20));
  browser.get(System.getenv().getOrDefault("SELENIUM_BASE_URL","http://127.0.0.1:5176"));
 }
 @AfterEach void fermer(){if(browser!=null)browser.quit();}
 By bouton(String label){return By.xpath("//button[normalize-space()=\""+label+"\"]");}
 void cliquer(By locator){wait.until(ExpectedConditions.elementToBeClickable(locator)).click();}
 void login(String email,String password){
  wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("email"))).sendKeys(email);
  browser.findElement(By.id("password")).sendKeys(password);cliquer(bouton("Se connecter"));
 }
 @Test void mauvaisMotDePasseRefuse(){
  login("client.a@example.test","incorrect");
  assertTrue(wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("[role=alert]"))).getText().contains("incorrect"));
 }
 @Test void detailCompteReserveAdministration(){
  login("admin@example.test","DemoAdmin123!");
  By row=By.xpath("//div[contains(@class,'admin-row')][.//strong[contains(.,'n° 1')]]");
  WebElement ligne=wait.until(ExpectedConditions.visibilityOfElementLocated(row));
  ligne.findElement(By.xpath(".//button[normalize-space()='Détail']")).click();
  var detail=wait.until(ExpectedConditions.visibilityOfElementLocated(By.cssSelector("[aria-label='Détail du compte']")));
  assertTrue(detail.getText().contains("client.a@example.test"));
  assertTrue(detail.getText().contains("Historique des opérations"));
  cliquer(bouton("Fermer le détail"));
  assertTrue(wait.until(ExpectedConditions.visibilityOfElementLocated(By.xpath("//h1[.='Supervision']"))).isDisplayed());
 }
 @Test void virementEtHistoriqueClient(){
  login("client.a@example.test","DemoClient123!");
  var source=wait.until(ExpectedConditions.visibilityOfElementLocated(By.id("source")));
  wait.until(d->new Select(source).getOptions().size()>1);
  new Select(source).selectByValue("1");
  browser.findElement(By.id("destination")).sendKeys("3");
  browser.findElement(By.id("amount")).sendKeys("10.00");
  cliquer(bouton("Vérifier"));
  cliquer(bouton("Confirmer / réessayer"));
  wait.until(ExpectedConditions.textToBePresentInElementLocated(By.cssSelector(".confirm"),"Virement effectué"));
  new Select(browser.findElement(By.id("historique"))).selectByValue("1");
  wait.until(ExpectedConditions.numberOfElementsToBe(By.cssSelector(".history li"),1));
  assertTrue(browser.findElement(By.cssSelector(".history li")).getText().contains("10.00 MAD"));
  assertTrue(browser.findElements(By.xpath("//h1[.='Supervision']")).isEmpty());
 }
}
