package ru.netology.web;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.ElementsCollection;
import com.codeborne.selenide.Selenide;
import com.codeborne.selenide.SelenideElement;
import org.junit.jupiter.api.Test;
import org.openqa.selenium.Keys;

import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

import static com.codeborne.selenide.Condition.*;
import static com.codeborne.selenide.Selectors.withText;
import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$$;

public class AppCardDeliveryTest {

    public String generateDate(int days, String pattern) {
        return LocalDate.now().plusDays(days).format(DateTimeFormatter.ofPattern(pattern));
    }

    @Test
    public void shouldHappyCaseTestPos1() {
        Selenide.open("http://localhost:9999");

        $(".form").$("[data-test-id='city'] input")
                .setValue("Москва");

        String date = generateDate(4, "dd.MM.yyyy");
        $(".form").$("[data-test-id='date'] input")
                .press(Keys.chord(Keys.SHIFT, Keys.HOME), Keys.BACK_SPACE)
                .setValue(date);

        $(".form").$("[data-test-id='name'] input").setValue("Иван Иванов");
        $(".form").$("[data-test-id='phone'] input").setValue("+79991234567");

        SelenideElement agreement = $(".form").$("[data-test-id='agreement']");
        if (!agreement.$("input").isSelected()) {
            agreement.click();
        }
        agreement.$("input").shouldBe(selected);

        $$("button").find(exactText("Забронировать")).click();

        // 1. Само уведомление видимо
        SelenideElement notification = $("[data-test-id='notification']");
        notification.shouldBe(visible, Duration.ofSeconds(15));

        // 2. Заголовок уведомления
        notification.$(".notification__title")
                .shouldHave(exactText("Успешно!"));

        // 3. Дата в уведомлении совпадает с введённой
        notification.$(".notification__content")
                .shouldHave(text("Встреча успешно забронирована на " + date));

        // 4. Уведомление можно закрыть (подтверждает, что это модалка успеха)
        notification.$(".notification__closer").click();
        notification.shouldNotBe(visible);
    }

    @Test
    public void shouldHappyCaseTestPos() {
        Selenide.open("http://localhost:9999");

        $(".form").$("[data-test-id='city'] input")
                .setValue("Москва");

        String date = generateDate(4, "dd.MM.yyyy");
        $(".form").$("[data-test-id='date'] input")
                .press(Keys.chord(Keys.SHIFT, Keys.HOME), Keys.BACK_SPACE)
                .setValue(date);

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
    public void shouldHappyCaseTest2Pos2() {
        Selenide.open("http://localhost:9999");
        $(".form").$("[data-test-id='city'] input").setValue("Мо");
        $$(".menu-item__control").find(exactText("Москва")).click();

        String date = generateDate(7, "dd.MM.yyyy");
        String day = String.valueOf(Integer.parseInt(date.substring(0, 2)));

        $(".form").$("[data-test-id='date'] input").click();

        // Календарь лежит в попапе с классом .calendar (а не в [data-test-id='calendar'])
        ElementsCollection days = $$(".calendar .calendar__day");
        days.findBy(exactText(day))
                .shouldBe(Condition.visible, Duration.ofSeconds(5))
                .click();

        $(".form").$("[data-test-id='name'] input").setValue("Иван Иванов");
        $(".form").$("[data-test-id='phone'] input").setValue("+79991234567");

        SelenideElement agreement = $(".form").$("[data-test-id='agreement']");
        if (!agreement.$("input").isSelected()) {
            agreement.click();
        }
        $$("button").find(exactText("Забронировать")).click();

        // Проверяем блок успеха и сообщение с датой запланированной встречи
        $("[data-test-id='notification']").shouldBe(Condition.visible, Duration.ofSeconds(15));
        $("[data-test-id='notification'] .notification__content")
                .shouldBe(Condition.visible, Duration.ofSeconds(5))
                .shouldHave(Condition.exactText("Встреча успешно забронирована на " + date));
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

        // Кликаем по дню из коллекции дней календаря (не по всей странице)
        ElementsCollection days = $$(".calendar .calendar__day");
        days.findBy(exactText(day))
                .shouldBe(Condition.visible, Duration.ofSeconds(5))
                .click();

        $(".form").$("[data-test-id='name'] input").setValue("Иван Иванов");
        $(".form").$("[data-test-id='phone'] input").setValue("+79991234567");

        SelenideElement agreement = $(".form").$("[data-test-id='agreement']");
        if (!agreement.$("input").isSelected()) {
            agreement.click();
        }

        $$("button").find(exactText("Забронировать")).click();

        // Проверяем видимость блока уведомления и текст сообщения с датой
        $("[data-test-id='notification']").shouldBe(Condition.visible, Duration.ofSeconds(15));
        $("[data-test-id='notification'] .notification__content")
                .shouldBe(Condition.visible, Duration.ofSeconds(5))
                .shouldHave(Condition.exactText("Встреча успешно забронирована на " + date));
    }
}
