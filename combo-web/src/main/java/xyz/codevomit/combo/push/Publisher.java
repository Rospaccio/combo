package xyz.codevomit.combo.push;

import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.methods.send.SendPhoto;
import org.telegram.telegrambots.meta.api.objects.InputFile;
import org.telegram.telegrambots.meta.api.objects.Message;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import xyz.codevomit.combo.bot.Combo;
import xyz.codevomit.combo.data.repo.SubscriptionRepository;
import xyz.codevomit.combo.data.telegram.Subscription;
import xyz.codevomit.combo.scrap.search.ComicsIds;
import xyz.codevomit.combo.scrap.search.Scraper;

import java.io.InputStream;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Slf4j
public class Publisher {

    private Combo combo;
    private SubscriptionRepository subRepo;
    private Scraper scraper;

    public Publisher(Combo combo, SubscriptionRepository subRepo) {
        this.combo = combo;
        this.subRepo = subRepo;
        this.scraper = new Scraper();
    }

    @Scheduled(fixedRate = 10000L)
    public void publish() {
        dispatch();
    }

    public synchronized void dispatch() {
        List<Subscription> allSubs = subRepo.findAll();

        for (Subscription subscription : allSubs) {

            Message message = null;
            for (String id : ComicsIds.IDS) {
                try {
                    InputStream stream = scraper.contentAsInputStream(id, LocalDate.now().minus(1, ChronoUnit.DAYS));
                    InputFile file = new InputFile(stream, id + " daily");
                    SendPhoto photo = SendPhoto.builder()
                            .photo(file)
                            .chatId(subscription.getChatId().toString())
                            .build();
                    message = combo.execute(photo);
                } catch (Exception te) {
                    log.error("Error!", te);
                }
            }
        }
    }
}
