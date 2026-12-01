package xyz.codevomit.combo.web;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.Configuration;
import org.springframework.format.FormatterRegistry;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;
import org.springframework.scheduling.support.CronTrigger;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;
import xyz.codevomit.combo.bot.Combo;
import xyz.codevomit.combo.data.DataService;
import xyz.codevomit.combo.data.repo.SubscriptionRepository;
import xyz.codevomit.combo.push.SubscriptionDispatcher;
import xyz.codevomit.combo.web.console.HelloController;
import xyz.codevomit.combo.web.ui.UnixTimeToStringFormatter;

import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;

@Configuration
@ComponentScan(basePackageClasses = HelloController.class)
@EnableScheduling
public class ComboWebConfiguration implements WebMvcConfigurer {

    @Bean
    @Autowired
    public Combo comboBot(@Value("${telegram.secretFile.name}") String secretFileName, DataService dataService){
        return new Combo(secretFileName, dataService);
    }

    @Bean
    @Autowired
    public TelegramBotsApi telegramBotsApi(Combo comboBot) throws TelegramApiException {
        TelegramBotsApi telegramBotsApi = new TelegramBotsApi(DefaultBotSession.class);
        telegramBotsApi.registerBot(comboBot);
        return telegramBotsApi;
    }

    @Override
    public void addFormatters(FormatterRegistry registry) {
        registry.addFormatter(new UnixTimeToStringFormatter());
    }

    @Bean
    @Autowired
    public SubscriptionDispatcher publisher(Combo combo, SubscriptionRepository subscriptionRepository){
        return new SubscriptionDispatcher(combo, subscriptionRepository);
    }

    @Bean
    @Autowired
    public TaskScheduler taskScheduler(SubscriptionDispatcher subscriptionDispatcher,
            @Value("${dispatcher.cronExpression:0 9 * * * *}") String cronExpression){
        ThreadPoolTaskScheduler taskScheduler = new ThreadPoolTaskScheduler();
        taskScheduler.initialize();
        taskScheduler.schedule(subscriptionDispatcher::dispatch, new CronTrigger(cronExpression));
        return taskScheduler;
    }
}
