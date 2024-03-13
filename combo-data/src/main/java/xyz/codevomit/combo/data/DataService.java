package xyz.codevomit.combo.data;

import xyz.codevomit.combo.data.repo.ReceivedMessageRepository;
import xyz.codevomit.combo.data.repo.SubscriptionRepository;
import xyz.codevomit.combo.data.repo.TelegramChatRepository;
import xyz.codevomit.combo.data.telegram.ReceivedMessage;
import xyz.codevomit.combo.data.telegram.Subscription;
import xyz.codevomit.combo.data.telegram.TelegramUser;

import java.time.ZonedDateTime;

public class DataService {

    private TelegramChatRepository telegramChatRepo;

    private ReceivedMessageRepository receivedMessageRepo;

    private SubscriptionRepository subRepo;

    public DataService(TelegramChatRepository telegramChatRepo,
            ReceivedMessageRepository receivedMessageRepo, SubscriptionRepository subRepo){

        this.telegramChatRepo = telegramChatRepo;
        this.receivedMessageRepo = receivedMessageRepo;
        this.subRepo = subRepo;
    }

    public ReceivedMessage saveReceivedMessage(Integer messageId,
            Long chatId,
            String username,
            String name,
            String surname,
            Integer unixDate,
            ZonedDateTime serverTime,
            String text){

        ReceivedMessage receivedMessage = new ReceivedMessage();
        receivedMessage.setMessageId(messageId);
        receivedMessage.setChatId(chatId);
        receivedMessage.setUsername(username);
        receivedMessage.setFirstName(name);
        receivedMessage.setSurname(surname);
        receivedMessage.setUnixTime(unixDate);
        receivedMessage.setServerTime(serverTime);
        receivedMessage.setText(text);

        return receivedMessageRepo.save(receivedMessage);
    }

    public Subscription saveSubscription(Subscription sub) {
        return  subRepo.save(sub);
    }

    public boolean isAlreadySubscribed(Subscription sub){
        try {
            Subscription found = subRepo.findOneByChatId(sub.getChatId());
            return found != null;
        }
        catch (Exception e){
            return true;
        }
    }
}
