package customer.my_cap_project.handler;

import cds.gen.catalogservice.Books_;
import com.sap.cds.ql.Insert;
import com.sap.cds.services.cds.CdsCreateEventContext;
import com.sap.cds.services.cds.CdsReadEventContext;
import com.sap.cds.services.handler.EventHandler;
import com.sap.cds.services.handler.annotations.After;
import com.sap.cds.services.handler.annotations.Before;
import com.sap.cds.services.handler.annotations.On;
import com.sap.cds.services.handler.annotations.ServiceName;
import com.sap.cds.services.persistence.PersistenceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import cds.gen.catalogservice.CatalogService_;

import java.util.Map;

@Component
@ServiceName("CatalogService")
public class CatalogServiceHandler implements EventHandler {
    @Autowired
    private PersistenceService db;

   @Before(event = "READ", entity = Books_.CDS_NAME)
    public void beforeRead(CdsReadEventContext context) {
       System.out.println("Books READ even before");

    }

    @On(event = "READ", entity = Books_.CDS_NAME)
    public void onReadBooks(CdsReadEventContext context) {
        System.out.println("Books READ Event Triggered");
    }

    @After(event = "READ",entity = Books_.CDS_NAME)
    public void afterRead(CdsReadEventContext context){
        System.out.println("After read" +      context.getResult().list());

    }

    @On(event = "CREATE", entity = Books_.CDS_NAME)
    public void create(CdsCreateEventContext context){
       context.getCqn().entries().forEach(entry->{
        entry.put("title","Modified "+entry.get("title"));
       });
        System.out.println("Saved .....@@@#####");

    }
}