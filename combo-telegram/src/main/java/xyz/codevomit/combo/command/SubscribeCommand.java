package xyz.codevomit.combo.command;

import org.telegram.telegrambots.meta.api.objects.Message;
import xyz.codevomit.combo.api.CommandPolicy;

public class SubscribeCommand extends ComboCommand{

    public SubscribeCommand(Message message) {
        super(message);
    }

    @Override
    public Object applyPolicy(CommandPolicy policy) {
        return policy.processSubscribeCommand(this);
    }
}
