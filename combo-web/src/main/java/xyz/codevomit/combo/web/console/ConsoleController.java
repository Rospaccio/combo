package xyz.codevomit.combo.web.console;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.View;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Chat;
import org.telegram.telegrambots.meta.api.objects.Message;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import xyz.codevomit.combo.bot.Combo;
import xyz.codevomit.combo.data.DataService;
import xyz.codevomit.combo.data.repo.ReceivedMessageRepository;
import xyz.codevomit.combo.data.repo.SubscriptionRepository;
import xyz.codevomit.combo.data.telegram.ReceivedMessage;
import xyz.codevomit.combo.data.telegram.Subscription;

import java.util.List;

@Controller
@RequestMapping("/console")
public class ConsoleController {

    @Autowired
    ReceivedMessageRepository msgRepo;

    @Autowired
    SubscriptionRepository subscriptionRepo;

    @Autowired
    Combo combo;

    @GetMapping
    public String main(Model model){

        updateMessages(model);
        return "console_main";
    }

    @PostMapping("/publish")
    public String publishToAll(Model model){

        List<Subscription> allSubs = subscriptionRepo.findAll();

        for(Subscription subscription: allSubs){
            Message message = new Message();
//            message.setText("TEST");
//            message.setChat(new Chat(subscription.getChatId(), "private"));
            SendMessage toSend = new SendMessage(subscription.getChatId().toString(), "TEST");
            try {
                combo.execute(toSend);
            }
            catch (TelegramApiException e){
                throw new RuntimeException(e);
            }
        }

        updateMessages(model);
        return "console_main";
    }

    private void updateMessages(Model model){

        List<ReceivedMessage> messages = msgRepo.findAll(Sort.by(Sort.Direction.DESC, "serverTime"));
        model.addAttribute("receivedMessages", messages);
    }
}
