package com.pajarito.pss;

public interface Subscriber {
   void receive(Message[] messages);
   String getName();
}
