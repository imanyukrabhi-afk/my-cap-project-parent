package customer.my_cap_project.handler;

import cds.gen.MyInput;
import cds.gen.MyOutput;
import cds.gen.my.emp.EmpDetails;
import cds.gen.myservice.MyService_;
import cds.gen.myservice.ProcessDataContext;
import com.sap.cds.services.handler.EventHandler;
import com.sap.cds.services.handler.annotations.On;
import com.sap.cds.services.handler.annotations.ServiceName;
import customer.my_cap_project.serviceDAO.EmployeeServiceDAO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
@ServiceName(MyService_.CDS_NAME)
public class MyServiceHander implements EventHandler {

    @Autowired
    private EmployeeServiceDAO employeeServiceDAO;

    @On(event = ProcessDataContext.CDS_NAME)
    public EmpDetails processData(ProcessDataContext input){
        System.out.println("Println data"+input.getParameterInfo());


       return employeeServiceDAO.saveEmpDetails(input.getData());
        //return "Hello";
    }

    @On(event = "readProcessData")
    public MyOutput readProcessData(){
        return employeeServiceDAO.getAllEmp();

    }

}
