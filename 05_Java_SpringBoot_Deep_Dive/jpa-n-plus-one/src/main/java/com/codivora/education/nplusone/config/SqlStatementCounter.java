package com.codivora.education.nplusone.config;

import java.util.Map;
import org.hibernate.cfg.AvailableSettings;
import org.hibernate.resource.jdbc.spi.StatementInspector;
import org.springframework.boot.autoconfigure.orm.jpa.HibernatePropertiesCustomizer;
import org.springframework.stereotype.Component;

@Component
public class SqlStatementCounter implements StatementInspector, HibernatePropertiesCustomizer {

  private static final ThreadLocal<int[]> SELECTS = ThreadLocal.withInitial(() -> new int[1]);

  @Override
  public String inspect(String sql) {
    if (sql != null && sql.stripLeading().regionMatches(true, 0, "select", 0, 6)) {
      SELECTS.get()[0]++;
    }
    return sql;
  }

  @Override
  public void customize(Map<String, Object> hibernateProperties) {
    hibernateProperties.put(AvailableSettings.STATEMENT_INSPECTOR, this);
  }

  public void reset() {
    SELECTS.get()[0] = 0;
  }

  public int selectCount() {
    return SELECTS.get()[0];
  }
}
