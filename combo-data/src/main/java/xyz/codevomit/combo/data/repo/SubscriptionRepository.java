package xyz.codevomit.combo.data.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import xyz.codevomit.combo.data.telegram.Subscription;

public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {

    public Subscription findOneByChatId(Long chatId);
}
