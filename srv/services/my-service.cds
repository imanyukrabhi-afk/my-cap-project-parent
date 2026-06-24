using { MyInput } from '../model/types';
using { MyOutput } from '../model/output-types';
using { EmpDetails } from '../model/EmpDetails-types';

service MyService {
    @require: 'Admin'
    action processData(data: MyInput)
        returns EmpDetails;
        //returns String;

   function readProcessData()
       returns MyOutput;

}