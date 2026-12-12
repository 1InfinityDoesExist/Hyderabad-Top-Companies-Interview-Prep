package com.codivora.education.outboxpattern.messaging;

import com.codivora.education.outboxpattern.dto.PublishedEventResponse;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import org.springframework.stereotype.Component;

@Component
public class PublishedEventLog {

  private final List<PublishedEventResponse> published = new CopyOnWriteArrayList<>();

  public void record(PublishedEventResponse event) {
    published.add(event);
  }

  public List<PublishedEventResponse> all() {
    return List.copyOf(published);
  }
}
