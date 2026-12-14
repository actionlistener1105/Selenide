package ru.netology.web;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.Keys;

import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selectors.byText;
import static com.codeborne.selenide.Selectors.withText;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$$;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class AppCardDeliveryTest {

    public String generateDate(int days, String pattern) {
        return LocalDate.now().plusDays(days).format(DateTimeFormatter.ofPattern(pattern));
    }

    @Test
    public void shouldHappyCaseTestPos() {
        Selenide.open("http://localhost:9999");

        $(".form").$("[data-test-id='city'] input")
                .setValue("Москва")
                .press(Keys.DOWN)
                .pressEnter();

        String date = generateDate(4, "dd.MM.yyyy");
        $(".form").$("[data-test-id='date'] input")
                .press(Keys.chord(Keys.SHIFT, Keys.HOME), Keys.BACK_SPACE)
                .setValue(date)
                .pressEscape();

        $(".form").$("[data-test-id='name'] input").setValue("Иван Иванов");
        $(".form").$("[data-test-id='phone'] input").setValue("+79991234567");

        SelenideElement agreement = $(".form").$("[data-test-id='agreement']");
        if (!agreement.$("input").isSelected()) {
            agreement.click();
        }

        $$("button").find(exactText("Забронировать")).click();

        $(withText("Успешно!")).shouldBe(visible, Duration.ofSeconds(15));
    }

    // Задача 2
    @Test
    public void shouldHappyCaseTest2Pos() {
        Selenide.open("http://localhost:9999");

        $(".form").$("[data-test-id='city'] input").setValue("Мо");
        $$(".menu-item__control").find(exactText("Москва")).click();

        String date = generateDate(7, "dd.MM.yyyy");
        String day = String.valueOf(Integer.parseInt(date.substring(0, 2)));

        $(".form").$("[data-test-id='date'] input").click();
        $(byText(day)).shouldBe(Condition.visible, Duration.ofSeconds(5)).click();

        $(".form").$("[data-test-id='name'] input").setValue("Иван Иванов");
        $(".form").$("[data-test-id='phone'] input").setValue("+79991234567");

        SelenideElement agreement = $(".form").$("[data-test-id='agreement']");
        if (!agreement.$("input").isSelected()) {
            agreement.click();
        }

        $$("button").find(exactText("Забронировать")).click();
        $(withText("Успешно!")).shouldBe(Condition.visible, Duration.ofSeconds(15));
    }

    // с переходом через новый год
    @Test
    public void shouldSurviveInNewYearPos() {
        Selenide.open("http://localhost:9999");

        $(".form").$("[data-test-id='city'] input").setValue("Мо");
        $$(".menu-item__control").find(exactText("Москва")).click();

        // дата +25 дней и расчёт, на сколько месяцев перелистнуть
        LocalDate today = LocalDate.now();
        LocalDate target = today.plusDays(25);
        String date = target.format(DateTimeFormatter.ofPattern("dd.MM.yyyy"));
        String day = String.valueOf(target.getDayOfMonth());

        int monthsAhead = (target.getYear() - today.getYear()) * 12
                + target.getMonthValue() - today.getMonthValue();

        $(".form").$("[data-test-id='date'] input").click();

        // перелистываем календарь на нужный месяц
        for (int i = 0; i < monthsAhead; i++) {
            $(".calendar__arrow_direction_right[data-step='1']").click();
        }

        // кликаем по дню по тексту и дожидаемся, что поле приняло нашу дату
        $(byText(day)).shouldBe(Condition.visible, Duration.ofSeconds(5)).click();
        $(".form").$("[data-test-id='date'] input").shouldHave(value(date), Duration.ofSeconds(5));

        $(".form").$("[data-test-id='name'] input").setValue("Иван Иванов");
        $(".form").$("[data-test-id='phone'] input").setValue("+79991234567");

        SelenideElement agreement = $(".form").$("[data-test-id='agreement']");
        if (!agreement.$("input").isSelected()) {
            agreement.click();
        }

        $$("button").find(exactText("Забронировать")).click();

        String notification = $(".notification").shouldBe(Condition.visible, Duration.ofSeconds(15)).getText();
        System.out.println("Уведомление: " + notification);

        assertTrue(notification.contains(date),
                "В уведомлении нет ожидаемой даты '" + date + "': " + notification);
    }

}
