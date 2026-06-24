package customer.my_cap_project.serviceDAO;

import cds.gen.MyInput;
import cds.gen.MyOutput;
import cds.gen.MyOutput_;
import cds.gen.my.emp.EmpDetails;
import cds.gen.my.emp.EmpDetails_;
import com.sap.cds.Result;
import com.sap.cds.Row;
import com.sap.cds.ql.Insert;
import com.sap.cds.ql.Select;
import com.sap.cds.ql.cqn.CqnInsert;
import com.sap.cds.ql.cqn.CqnSelect;
import com.sap.cds.services.persistence.PersistenceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class EmployeeServiceDAO {
    @Autowired
    private PersistenceService persistenceService;

    public EmpDetails saveEmpDetails(MyInput para){

        EmpDetails emp=EmpDetails.create();
        emp.setAge(para.getAge());
        emp.setCity(para.getCity());
        emp.setName(para.getName());
        CqnInsert insert= Insert.into(EmpDetails_.CDS_NAME).entry(emp);

       return persistenceService.run(insert).single(EmpDetails.class);

    }

    public MyOutput getAllEmp() {
        CqnSelect select= Select.from(EmpDetails_.class);
        Result rs= persistenceService.run(select);
       return rs.single(MyOutput.class);
    }
}
