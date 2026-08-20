package io.mydonate.mypayments.api.event;

import io.mydonate.mypayments.shop.request.GetPurchasesRequest;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.event.Event;
import org.bukkit.event.HandlerList;

@Getter
@Setter
public final class PurchaseApproveEvent extends Event {

    public static HandlerList handlerList = new HandlerList();

    private final GetPurchasesRequest.Result result;

    public PurchaseApproveEvent(GetPurchasesRequest.Result result) {
        super(true);
        this.result = result;
    }

    @Override
    public HandlerList getHandlers() {
        return handlerList;
    }

    public static HandlerList getHandlerList() {
        return handlerList;
    }
}
