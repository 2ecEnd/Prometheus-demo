package com.example.premetheusdemo.services.interfaces;

public interface QueueService {

    Integer pollElement();

    Boolean offerElement(Integer element);
}