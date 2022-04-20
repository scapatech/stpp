package com.scapatech.sdom.task;


import com.scapatech.sdom.utils.version.tasklang.Versions;
import com.scapatech.sdom.validate.ElementValidationTemplate;
import com.scapatech.sdom.validate.ValidatorException;

/**
 * 	@author Stefan Daume, Steven McGovern.
 *	@version	2.0, 04/04/03
 */
public class TaskValidationTemplate {
    // TASK LANGUAGE 1.0 /////////////////--------------------------
    private static ElementValidationTemplate describe_1_0       = new DescribeTemplate_1_0();
    private static ElementValidationTemplate usecase_1_0        = new UsecaseTemplate_1_0();
    private static ElementValidationTemplate declare_1_0        = new DeclareTemplate_1_0();
    private static ElementValidationTemplate execute_1_0        = new ExecuteTemplate_1_0();
    private static ElementValidationTemplate group_1_0          = new GroupTemplate_1_0();
    private static ElementValidationTemplate picker_1_0         = new PickerTemplate_1_0();
    private static ElementValidationTemplate fixed_1_0          = new FixedTemplate_1_0();
    private static ElementValidationTemplate index_1_0          = new IndexTemplate_1_0();
    private static ElementValidationTemplate uniform_1_0        = new UniformTemplate_1_0();
    private static ElementValidationTemplate parameter_1_0      = new ParameterTemplate_1_0();
    private static ElementValidationTemplate sampled_1_0        = new SampledTemplate_1_0();
    private static ElementValidationTemplate variant_1_0        = new VariantTemplate_1_0();
    private static ElementValidationTemplate call_1_0           = new CallTemplate_1_0();
    private static ElementValidationTemplate data_1_0           = new DataTemplate_1_0();
    private static ElementValidationTemplate in_1_0             = new InTemplate_1_0();
    private static ElementValidationTemplate out_1_0            = new OutTemplate_1_0();
    private static ElementValidationTemplate wait_1_0           = new WaitTemplate_1_0();
    private static ElementValidationTemplate mark_1_0           = new MarkTemplate_1_0();
    private static ElementValidationTemplate timer_1_0          = new TimerTemplate_1_0();
    private static ElementValidationTemplate embed_1_0          = new EmbedTemplate_1_0();
    
    
    // TASK LANGUAGE 2.0 /////////////////--------------------------
    private static ElementValidationTemplate describe_2_0       = new DescribeTemplate_2_0();
    private static ElementValidationTemplate usecase_2_0        = new UsecaseTemplate_2_0();
    private static ElementValidationTemplate declare_2_0        = new DeclareTemplate_2_0();
    private static ElementValidationTemplate execute_2_0        = new ExecuteTemplate_2_0();
    private static ElementValidationTemplate group_2_0          = new GroupTemplate_2_0();
    private static ElementValidationTemplate picker_2_0         = new PickerTemplate_2_0();
    private static ElementValidationTemplate fixed_2_0          = new FixedTemplate_2_0();
    private static ElementValidationTemplate index_2_0          = new IndexTemplate_2_0();
    private static ElementValidationTemplate uniform_2_0        = new UniformTemplate_2_0();
    private static ElementValidationTemplate parameter_2_0      = new ParameterTemplate_2_0();
    private static ElementValidationTemplate sampled_2_0        = new SampledTemplate_2_0();
    private static ElementValidationTemplate variant_2_0        = new VariantTemplate_2_0();
    private static ElementValidationTemplate call_2_0           = new CallTemplate_2_0();
    private static ElementValidationTemplate data_2_0           = new DataTemplate_2_0();
    private static ElementValidationTemplate in_2_0             = new InTemplate_2_0();
    private static ElementValidationTemplate out_2_0            = new OutTemplate_2_0();
    private static ElementValidationTemplate wait_2_0           = new WaitTemplate_2_0();
    private static ElementValidationTemplate mark_2_0           = new MarkTemplate_2_0();
    private static ElementValidationTemplate timer_2_0          = new TimerTemplate_2_0();
    private static ElementValidationTemplate embed_2_0          = new EmbedTemplate_2_0();
    
    private static ElementValidationTemplate calculation_2_0    = new CalculationTemplate_2_0();
    private static ElementValidationTemplate item_2_0           = new ItemTemplate_2_0();
    private static ElementValidationTemplate operator_2_0       = new OperatorTemplate_2_0();
    private static ElementValidationTemplate unique_2_0         = new UniqueTemplate_2_0();
    private static ElementValidationTemplate string_2_0         = new StringTemplate_2_0();
    private static ElementValidationTemplate complexField_2_0   = new ComplexFieldTemplate_2_0();
    private static ElementValidationTemplate task_sequential_2_0= new Task_SequentialTemplate_2_0();
    private static ElementValidationTemplate test_sequential_2_0= new Test_SequentialTemplate_2_0();
    
    static ElementValidationTemplate getValidationTemplate(TaskElement e, short version) throws ValidatorException {
        if (version == Versions.V1_0) {
           return getValidationTemplate_1_0(e);
        } else if (version == Versions.V2_0) {
           return getValidationTemplate_2_0(e); 
        } else {
           throw new ValidatorException("Unsupported version: no templates available.");   
        }
    }   
    
    
    private static ElementValidationTemplate getValidationTemplate_1_0(TaskElement e) 
                                                             throws ValidatorException {
        Class c = e.getClass();
        
        if (c == DescribeElement.class) {
           return describe_1_0;  
        } else if (c == UsecaseElement.class) {
           return usecase_1_0;
        } else if (c == DeclareElement.class) {
           return declare_1_0;  
        } else if (c == ExecuteElement.class) {
           return execute_1_0;   
        } else if (c == GroupElement.class) {
           return group_1_0;   
        } else if (c == PickerElement.class) {
           return picker_1_0;   
        } else if (c == FixedElement.class) {
           return fixed_1_0;   
        } else if (c == IndexElement.class) {
           return index_1_0;   
        } else if (c == UniformElement.class) {
           return uniform_1_0;   
        } else if (c == ParameterElement.class) {
           return parameter_1_0; 
        } else if (c == SampledElement.class) {
           return sampled_1_0;
        } else if (c == VariantElement.class) {
           return variant_1_0;  
        } else if (c == CallElement.class) {
           return call_1_0;   
        } else if (c == DataElement.class) {
           return data_1_0;   
        } else if (c == InElement.class) {
           return in_1_0;   
        } else if (c == OutElement.class) {
           return out_1_0;   
        } else if (c == WaitElement.class) {
           return wait_1_0;   
        } else if (c == MarkElement.class) {
           return mark_1_0;   
        } else if (c == TimerElement.class) {
           return timer_1_0; 
        } else if (c == EmbedElement.class) {
           return embed_1_0; 
        } else {
           throw new ValidatorException("Unknown element: no validation template available for ...");    
        }
    }
    
    private static ElementValidationTemplate getValidationTemplate_2_0(TaskElement e) 
                                                             throws ValidatorException {
        Class c = e.getClass();        
        
        if (c == DescribeElement.class) {
           return describe_2_0;  
        } else if (c == UsecaseElement.class) {
           return usecase_2_0;
        } else if (c == DeclareElement.class) {
           return declare_2_0;  
        } else if (c == ExecuteElement.class) {
           return execute_2_0;   
        } else if (c == GroupElement.class) {
           return group_2_0;   
        } else if (c == PickerElement.class) {
           return picker_2_0;   
        } else if (c == FixedElement.class) {
           return fixed_2_0;   
        } else if (c == IndexElement.class) {
           return index_2_0;   
        } else if (c == UniformElement.class) {
           return uniform_2_0;   
        } else if (c == ParameterElement.class) {
           return parameter_2_0; 
        } else if (c == SampledElement.class) {
           return sampled_2_0;
        } else if (c == VariantElement.class) {
           return variant_2_0;  
        } else if (c == CallElement.class) {
           return call_2_0;   
        } else if (c == DataElement.class) {
           return data_2_0;   
        } else if (c == InElement.class) {
           return in_2_0;   
        } else if (c == OutElement.class) {
           return out_2_0;   
        } else if (c == WaitElement.class) {
           return wait_2_0;   
        } else if (c == MarkElement.class) {
           return mark_2_0;   
        } else if (c == TimerElement.class) {
           return timer_2_0; 
        } else if (c == EmbedElement.class) {
           return embed_2_0; 
        } else if (c == CalculationElement.class) {
           return calculation_2_0;   
        } else if (c == ItemElement.class) {
           return item_2_0;   
        } else if (c == OperatorElement.class) {
           return operator_2_0;   
        } else if (c == UniqueElement.class) {
           return unique_2_0; 
        } else if (c == StringElement.class) {
           return string_2_0;
        } else if (c == Task_SequentialElement.class) {
           return task_sequential_2_0;
        } else if (c == Test_SequentialElement.class) {
           return test_sequential_2_0;
        } else if (c == ComplexFieldElement.class) {
		   return complexField_2_0;
        }
        else {        	        	
           throw new ValidatorException("Unknown element: no validation template available for ...");    
        }
    }
    
    
    public static ElementValidationTemplate[] getTemplates(short version) throws ValidatorException {
        if (version == Versions.V1_0) {
           return getTemplates_1_0();
        } else if (version == Versions.V2_0) {
           return getTemplates_2_0(); 
        } else {
           throw new ValidatorException("Unsupported version: no templates available.");   
        }
    }   

    private static ElementValidationTemplate[] getTemplates_1_0() {
        ElementValidationTemplate[] templates = new ElementValidationTemplate[20];
        
        templates[0] = describe_1_0;  
        templates[1] = usecase_1_0;
        templates[2] = declare_1_0;  
        templates[3] = execute_1_0;   
        templates[4] = group_1_0;   
        templates[5] = picker_1_0;   
        templates[6] = fixed_1_0;   
        templates[7] = index_1_0;   
        templates[8] = uniform_1_0;   
        templates[9] = parameter_1_0; 
        templates[10] = sampled_1_0;
        templates[11] = variant_1_0;  
        templates[12] = call_1_0;   
        templates[13] = data_1_0;   
        templates[14] = in_1_0;   
        templates[15] = out_1_0;   
        templates[16] = wait_1_0;   
        templates[17] = mark_1_0;   
        templates[18] = timer_1_0; 
        templates[19] = embed_1_0; 

		return templates;
    }

    private static ElementValidationTemplate[] getTemplates_2_0() {
        ElementValidationTemplate[] templates = new ElementValidationTemplate[27];
        
        templates[0] = describe_2_0;  
        templates[1] = usecase_2_0;
        templates[2] = declare_2_0;  
        templates[3] = execute_2_0;   
        templates[4] = group_2_0;   
        templates[5] = picker_2_0;   
        templates[6] = fixed_2_0;   
        templates[7] = index_2_0;   
        templates[8] = uniform_2_0;   
        templates[9] = parameter_2_0; 
        templates[10] = sampled_2_0;
        templates[11] = variant_2_0;  
        templates[12] = call_2_0;   
        templates[13] = data_2_0;   
        templates[14] = in_2_0;   
        templates[15] = out_2_0;   
        templates[16] = wait_2_0;   
        templates[17] = mark_2_0;   
        templates[18] = timer_2_0; 
        templates[19] = embed_2_0; 
        templates[20] = calculation_2_0;   
        templates[21] = item_2_0;   
        templates[22] = operator_2_0;   
        templates[23] = unique_2_0; 
        templates[24] = string_2_0; 
        templates[25] = task_sequential_2_0; 
        templates[26] = test_sequential_2_0; 
        
        return templates;
    }
    
} 


//////////////////////////////////////// Task Language 1.0

class DescribeTemplate_1_0 extends ElementValidationTemplate {

    public DescribeTemplate_1_0() {
        super();
        
        // the described element/class
        describedClass = DescribeElement.class;

        // valid child elements
        validChildren       = null;

        childCardinality    = null;

        // attribute validation information
        validAttributes     = null;
        
        mandatory           = null;
        
        defaultValues       = null;
        
        attributeTypes      = null;
        
        enumAttrValues      = null;
    
        // value validation information
        mixedContent        = Boolean.TRUE; // alternatively this could be null, thus null is interpreted as false
        valueType           = null;
        defaultValue        = null;
        enumValValues       = null;
    }
}



class UsecaseTemplate_1_0 extends ElementValidationTemplate {

    public UsecaseTemplate_1_0() {
        super();
        
        // the described element/class
        describedClass = UsecaseElement.class;

        // valid child elements
        validChildren       = new Class[3];
        validChildren[0]    = DescribeElement.class;
        validChildren[1]    = DeclareElement.class;
        validChildren[2]    = ExecuteElement.class;

        childCardinality    = new byte[3];
        childCardinality[0] = ElementValidationTemplate.ONCE_OR_NOT;
        childCardinality[1] = ElementValidationTemplate.ONCE_ONLY;
        childCardinality[2] = ElementValidationTemplate.ONCE_ONLY;

        // attribute validation information
        validAttributes     = new String[2];
        validAttributes[0]  = "name";
        validAttributes[1]  = "application";
        
        mandatory           = new boolean[2];
        mandatory[0]        = false;
        mandatory[1]        = true;
        
        defaultValues       = null;
        
        attributeTypes      = null;
        
        enumAttrValues      = null;
    
        // value validation information
        mixedContent        = Boolean.FALSE; // alternatively this could be null, thus null is interpreted as false
        valueType           = null;
        defaultValue        = null;
        enumValValues       = null;
    }
}


class DeclareTemplate_1_0 extends ElementValidationTemplate {

    public DeclareTemplate_1_0() {
        super();
        
        // the described element/class
        describedClass = DeclareElement.class;

        // valid child elements
        validChildren       = new Class[2];
        validChildren[0]    = ParameterElement.class;
        validChildren[1]    = GroupElement.class;

        childCardinality    = new byte[2];
        childCardinality[0] = ElementValidationTemplate.ZERO_OR_MORE;
        childCardinality[1] = ElementValidationTemplate.ZERO_OR_MORE;

        // attribute validation information
        validAttributes     = null;
        
        mandatory           = null;
        
        defaultValues       = null;
        
        attributeTypes      = null;
        
        enumAttrValues      = null;
    
        // value validation information
        mixedContent        = Boolean.FALSE; // alternatively this could be null, thus null is interpreted as false
        valueType           = null;
        defaultValue        = null;
        enumValValues       = null;
    }
}


class ExecuteTemplate_1_0 extends ElementValidationTemplate {

    public ExecuteTemplate_1_0() {
        super();
        
        // the described element/class
        describedClass = ExecuteElement.class;

        // valid child elements
        validChildren       = new Class[5];
        validChildren[0]    = CallElement.class;        
        validChildren[1]    = WaitElement.class;
        validChildren[2]    = TimerElement.class;
        validChildren[3]    = MarkElement.class;
        validChildren[4]    = EmbedElement.class;

        childCardinality    = new byte[5];
        childCardinality[0] = ElementValidationTemplate.ZERO_OR_MORE;
        childCardinality[1] = ElementValidationTemplate.ZERO_OR_MORE;
        childCardinality[2] = ElementValidationTemplate.ZERO_OR_MORE;
        childCardinality[3] = ElementValidationTemplate.ZERO_OR_MORE;
        childCardinality[4] = ElementValidationTemplate.ZERO_OR_MORE;

        // attribute validation information
        validAttributes     = null;
        
        mandatory           = null;
        
        defaultValues       = null;
        
        attributeTypes      = null;
        
        enumAttrValues      = null;
    
        // value validation information
        mixedContent        = Boolean.FALSE; // alternatively this could be null, thus null is interpreted as false
        valueType           = null;
        defaultValue        = null;
        enumValValues       = null;
    }
}


class GroupTemplate_1_0 extends ElementValidationTemplate {

    public GroupTemplate_1_0() {
        super();
        
        // the described element/class
        describedClass = GroupElement.class;

        // valid child elements
        validChildren       = new Class[2];
        validChildren[0]    = DescribeElement.class;
        validChildren[1]    = PickerElement.class;

        childCardinality    = new byte[2];
        childCardinality[0] = ElementValidationTemplate.ONCE_OR_NOT;
        childCardinality[1] = ElementValidationTemplate.ONCE_OR_NOT;

        // attribute validation information
        validAttributes     = new String[1];
        validAttributes[0]  = "name";
        
        mandatory           = new boolean[1];
        mandatory[0]        = true;
        
        defaultValues       = null;
        
        attributeTypes      = null;
        
        enumAttrValues      = null;
    
        // value validation information
        mixedContent        = Boolean.FALSE; // alternatively this could be null, thus null is interpreted as false
        valueType           = null;
        defaultValue        = null;
        enumValValues       = null;
    }
}


class PickerTemplate_1_0 extends ElementValidationTemplate {

    public PickerTemplate_1_0() {
        super();
        
        // the described element/class
        describedClass = PickerElement.class;

        // valid child elements
        validChildren       = new Class[4];
        validChildren[0]    = DescribeElement.class;
        validChildren[1]    = FixedElement.class;
        validChildren[2]    = IndexElement.class;
        validChildren[3]    = UniformElement.class;

        childCardinality    = new byte[4];
        childCardinality[0] = ElementValidationTemplate.ONCE_OR_NOT;
        childCardinality[1] = ElementValidationTemplate.ONCE_OR_MORE;
        childCardinality[2] = ElementValidationTemplate.ONCE_OR_MORE;
        childCardinality[3] = ElementValidationTemplate.ONCE_OR_MORE;

        // attribute validation information
        validAttributes     = null;
        
        mandatory           = null;
        
        defaultValues       = null;
        
        attributeTypes      = null;
        
        enumAttrValues      = null;
    
        // value validation information
        mixedContent        = Boolean.FALSE; // alternatively this could be null, thus null is interpreted as false
        valueType           = null;
        defaultValue        = null;
        enumValValues       = null;
    }
}


class FixedTemplate_1_0 extends ElementValidationTemplate {

    public FixedTemplate_1_0() {
        super();
        
        // the described element/class
        describedClass = FixedElement.class;

        // valid child elements
        validChildren       = new Class[1];
        validChildren[0]    = DescribeElement.class;

        childCardinality    = new byte[1];
        childCardinality[0] = ElementValidationTemplate.ONCE_OR_NOT;

        // attribute validation information
        validAttributes     = new String[1];
        validAttributes[0]  = "value";
        
        mandatory           = new boolean[1];
        mandatory[0]        = false;
        
        defaultValues       = null;
        
        attributeTypes      = null;
        
        enumAttrValues      = null;
    
        // value validation information
        mixedContent        = Boolean.FALSE; // alternatively this could be null, thus null is interpreted as false
        valueType           = null;
        defaultValue        = null;
        enumValValues       = null;
    }
}

class IndexTemplate_1_0 extends ElementValidationTemplate {

    public IndexTemplate_1_0() {
        super();
        
        // the described element/class
        describedClass = IndexElement.class;

        // valid child elements
        validChildren       = new Class[1];
        validChildren[0]    = DescribeElement.class;

        childCardinality    = new byte[1];
        childCardinality[0] = ElementValidationTemplate.ONCE_OR_NOT;

        // attribute validation information
        validAttributes     = new String[1];
        validAttributes[0]  = "wraps";
        
        mandatory           = new boolean[1];
        mandatory[0]        = false;
        
        defaultValues       = new String[1];
        defaultValues[0]    = "no";
        
        attributeTypes      = null;
        
        enumAttrValues      = new String[1][2];
        enumAttrValues[0][0]= "yes";
        enumAttrValues[0][1]= "no";
    
        // value validation information
        mixedContent        = Boolean.FALSE; // alternatively this could be null, thus null is interpreted as false
        valueType           = null;
        defaultValue        = null;
        enumValValues       = null;
    }
}

class UniformTemplate_1_0 extends ElementValidationTemplate {

    public UniformTemplate_1_0() {
        super();
        
        // the described element/class
        describedClass = UniformElement.class;

        // valid child elements
        validChildren       = new Class[1];
        validChildren[0]    = DescribeElement.class;

        childCardinality    = new byte[1];
        childCardinality[0] = ElementValidationTemplate.ONCE_OR_NOT;

        // attribute validation information
        validAttributes     = null;
        
        mandatory           = null;
        
        defaultValues       = null;
        
        attributeTypes      = null;
        
        enumAttrValues      = null;
    
        // value validation information
        mixedContent        = Boolean.FALSE; // alternatively this could be null, thus null is interpreted as false
        valueType           = null;
        defaultValue        = null;
        enumValValues       = null;
    }
}


class ParameterTemplate_1_0 extends ElementValidationTemplate {

    public ParameterTemplate_1_0() {
        super();
        
        // the described element/class
        describedClass = ParameterElement.class;

        // valid child elements
        validChildren       = new Class[3];
        validChildren[0]    = DescribeElement.class;
        validChildren[1]    = SampledElement.class;
        validChildren[2]    = VariantElement.class;
        
        childCardinality    = new byte[3];
        childCardinality[0] = ElementValidationTemplate.ONCE_OR_NOT;
        childCardinality[1] = ElementValidationTemplate.ONCE_ONLY;
        childCardinality[2] = ElementValidationTemplate.ZERO_OR_MORE;
    
        // attribute validation information
        validAttributes     = new String[5];
        validAttributes[0]  = "name";
        validAttributes[1]  = "group";
        validAttributes[2]  = "type";
        validAttributes[3]  = "context";
        validAttributes[4]  = "variable";

        mandatory           = new boolean[5];
        mandatory[0]        = true;
        mandatory[1]        = false;
        mandatory[2]        = true;
        mandatory[3]        = false;
        mandatory[4]        = false;
        
        defaultValues       = new String[5];
        defaultValues[4]    = "no";
        
        
        attributeTypes      = null;
        
        enumAttrValues      = new String[5][10];
        enumAttrValues[2][0]= "byte";
        enumAttrValues[2][1]= "short";
        enumAttrValues[2][2]= "int";
        enumAttrValues[2][3]= "long";
        enumAttrValues[2][4]= "float";
        enumAttrValues[2][5]= "double";
        enumAttrValues[2][6]= "string";
        enumAttrValues[2][7]= "block";
        enumAttrValues[2][8]= "opaque";
        enumAttrValues[2][9]= "context";

        enumAttrValues[4][0]= "yes";
        enumAttrValues[4][1]= "no";

        // value validation information
        mixedContent        = Boolean.FALSE; // alternatively this could be null, thus null is interpreted as false
        valueType           = null;
        defaultValue        = null;
        enumValValues       = null;
    }
}

class SampledTemplate_1_0 extends ElementValidationTemplate {

    public SampledTemplate_1_0() {
        super();
        
        // the described element/class
        describedClass = SampledElement.class;

        // valid child elements
        validChildren       = null;

        childCardinality    = null;

        // attribute validation information
        validAttributes     = new String[1];
        validAttributes[0]  = "intent";
        
        mandatory           = new boolean[1];
        mandatory[0]        = false;
        
        defaultValues       = new String[1];
        defaultValues[0]    = "in";
        
        attributeTypes      = null;
        
        enumAttrValues      = new String[1][2];
        enumAttrValues[0][0]= "in";
        enumAttrValues[0][1]= "out";
    
        // value validation information
        mixedContent        = Boolean.TRUE; // alternatively this could be null, thus null is interpreted as false
        valueType           = null;
        defaultValue        = null;
        enumValValues       = null;
    }
}


class VariantTemplate_1_0 extends ElementValidationTemplate {

    public VariantTemplate_1_0() {
        super();
        
        // the described element/class
        describedClass = VariantElement.class;

        // valid child elements
        validChildren       = null;

        childCardinality    = null;

        // attribute validation information
        validAttributes     = new String[1];
        validAttributes[0]  = "reuse";
        
        mandatory           = new boolean[1];
        mandatory[0]        = false;
        
        defaultValues       = null;
        
        attributeTypes      = null;
        
        enumAttrValues      = null;
    
        // value validation information
        mixedContent        = Boolean.TRUE; // alternatively this could be null, thus null is interpreted as false
        valueType           = null;
        defaultValue        = null;
        enumValValues       = null;
    }
}


class CallTemplate_1_0 extends ElementValidationTemplate {

    public CallTemplate_1_0() {
        super();
        
        // the described element/class
        describedClass = CallElement.class;

        // valid child elements
        validChildren       = new Class[2];
        validChildren[0]    = DescribeElement.class;
        validChildren[1]    = DataElement.class;

        childCardinality    = new byte[2];
        childCardinality[0] = ElementValidationTemplate.ONCE_OR_NOT;
        childCardinality[1] = ElementValidationTemplate.ZERO_OR_MORE;

        // attribute validation information
        validAttributes     = new String[3];
        validAttributes[0]  = "procedure";
        validAttributes[1]  = "duration";
        validAttributes[2]  = "return";

        mandatory           = new boolean[3];
        mandatory[0]        = true;
        mandatory[1]        = true;
        mandatory[2]        = false;

        defaultValues       = new String[3];
        defaultValues[2]    = "0";
        
        attributeTypes      = null;
        
        enumAttrValues      = null;
    
        // value validation information
        mixedContent        = Boolean.FALSE; // alternatively this could be null, thus null is interpreted as false
        valueType           = null;
        defaultValue        = null;
        enumValValues       = null;
    }
}


class DataTemplate_1_0 extends ElementValidationTemplate {

    public DataTemplate_1_0() {
        super();
        
        // the described element/class
        describedClass = DataElement.class;

        // valid child elements
        validChildren       = new Class[3];
        validChildren[0]    = DescribeElement.class;
        validChildren[1]    = InElement.class;
        validChildren[2]    = OutElement.class;

        childCardinality    = new byte[3];
        childCardinality[0] = ElementValidationTemplate.ONCE_OR_NOT;
        childCardinality[1] = ElementValidationTemplate.ONCE_OR_NOT;
        childCardinality[2] = ElementValidationTemplate.ONCE_OR_NOT;

        // attribute validation information
        validAttributes     = new String[1];
        validAttributes[0]  = "argument";

        mandatory           = new boolean[1];
        mandatory[0]        = false;

        defaultValues       = null;
        
        attributeTypes      = null;
        
        enumAttrValues      = null;
    
        // value validation information
        mixedContent        = Boolean.FALSE; // alternatively this could be null, thus null is interpreted as false
        valueType           = null;
        defaultValue        = null;
        enumValValues       = null;
    }
}

class InTemplate_1_0 extends ElementValidationTemplate {

    public InTemplate_1_0() {
        super();
        
        // the described element/class
        describedClass = InElement.class;

        // valid child elements
        validChildren       = new Class[1];
        validChildren[0]    = InElement.class;

        childCardinality    = new byte[1];
        childCardinality[0] = ElementValidationTemplate.ZERO_OR_MORE;

        // attribute validation information
        validAttributes     = new String[3];
        validAttributes[0]  = "parameter";
        validAttributes[1]  = "type";
        validAttributes[2]  = "context";

        mandatory           = new boolean[3];
        mandatory[0]        = false;
        mandatory[1]        = false;
        mandatory[2]        = false;

        defaultValues       = null;
        
        attributeTypes      = null;
        
        enumAttrValues      = null;
    
        // value validation information
        mixedContent        = Boolean.TRUE; // alternatively this could be null, thus null is interpreted as false
        valueType           = null;
        defaultValue        = null;
        enumValValues       = null;
    }
}

class OutTemplate_1_0 extends ElementValidationTemplate {

    public OutTemplate_1_0() {
        super();
        
        // the described element/class
        describedClass = OutElement.class;

        // valid child elements
        validChildren       = null;

        childCardinality    = null;

        // attribute validation information
        validAttributes     = new String[3];
        validAttributes[0]  = "parameter";
        validAttributes[1]  = "type";
        validAttributes[2]  = "context";

        mandatory           = new boolean[3];
        mandatory[0]        = false;
        mandatory[1]        = false;
        mandatory[2]        = false;

        defaultValues       = null;
        
        attributeTypes      = null;
        
        enumAttrValues      = null;
    
        // value validation information
        mixedContent        = Boolean.TRUE; // alternatively this could be null, thus null is interpreted as false
        valueType           = null;
        defaultValue        = null;
        enumValValues       = null;
    }
}


class WaitTemplate_1_0 extends ElementValidationTemplate {

    public WaitTemplate_1_0() {
        super();
        
        // the described element/class
        describedClass = WaitElement.class;

        // valid child elements
        validChildren       = new Class[1];
        validChildren[0]    = DescribeElement.class;

        childCardinality    = new byte[1];
        childCardinality[0] = ElementValidationTemplate.ONCE_OR_NOT;

        // attribute validation information
        validAttributes     = new String[2];
        validAttributes[0]  = "duration";
        validAttributes[1]  = "type";

        mandatory           = new boolean[2];
        mandatory[0]        = true;
        mandatory[1]        = false;

        defaultValues       = new String[2];
        defaultValues[1]    = "human";
        
        attributeTypes      = null;
        
        enumAttrValues      = new String[2][2];
        enumAttrValues[1][0]= "human";
        enumAttrValues[1][1]= "machine";
    
        // value validation information
        mixedContent        = Boolean.FALSE; // alternatively this could be null, thus null is interpreted as false
        valueType           = null;
        defaultValue        = null;
        enumValValues       = null;
    }
}


class MarkTemplate_1_0 extends ElementValidationTemplate {

    public MarkTemplate_1_0() {
        super();
        
        // the described element/class
        describedClass = MarkElement.class;

        // valid child elements
        validChildren       = new Class[1];
        validChildren[0]    = DescribeElement.class;

        childCardinality    = new byte[1];
        childCardinality[0] = ElementValidationTemplate.ONCE_OR_NOT;

        // attribute validation information
        validAttributes     = new String[2];
        validAttributes[0]  = "name";
        validAttributes[1]  = "type";

        mandatory           = new boolean[2];
        mandatory[0]        = true;
        mandatory[1]        = true;

        defaultValues       = null;
        
        attributeTypes      = null;
        
        enumAttrValues      = new String[2][2];
        enumAttrValues[1][0]= "start";
        enumAttrValues[1][1]= "finish";
    
        // value validation information
        mixedContent        = Boolean.FALSE; // alternatively this could be null, thus null is interpreted as false
        valueType           = null;
        defaultValue        = null;
        enumValValues       = null;
    }
}

class TimerTemplate_1_0 extends ElementValidationTemplate {

    public TimerTemplate_1_0() {
        super();
        
        // the described element/class
        describedClass = TimerElement.class;

        // valid child elements
        validChildren       = new Class[1];
        validChildren[0]    = DescribeElement.class;

        childCardinality    = new byte[1];
        childCardinality[0] = ElementValidationTemplate.ONCE_OR_NOT;

        // attribute validation information
        validAttributes     = new String[4];
        validAttributes[0]  = "name";
        validAttributes[1]  = "type";
        validAttributes[2]  = "timed";
        validAttributes[3]  = "prefersCollapsed";

        mandatory           = new boolean[4];
        mandatory[0]        = true;
        mandatory[1]        = true;
        mandatory[2]        = false;
        mandatory[3]        = false;

        defaultValues       = new String[4];
        defaultValues[2]    = "yes";
        defaultValues[3]    = "yes";

        attributeTypes      = null;
        
        enumAttrValues      = new String[4][2];
        enumAttrValues[1][0]= "start";
        enumAttrValues[1][1]= "finish";
    
        // value validation information
        mixedContent        = Boolean.FALSE; // alternatively this could be null, thus null is interpreted as false
        valueType           = null;
        defaultValue        = null;
        enumValValues       = null;
    }
}


class EmbedTemplate_1_0 extends ElementValidationTemplate {

    public EmbedTemplate_1_0() {
        super();
        
        // the described element/class
        describedClass = EmbedElement.class;

        // valid child elements
        validChildren       = null;

        childCardinality    = null;

        // attribute validation information
        validAttributes     = new String[1];
        validAttributes[0]  = "verbatim";

        mandatory           = new boolean[1];
        mandatory[0]        = false;

        defaultValues       = new String[1];
        defaultValues[0]    = "yes";
        
        attributeTypes      = null;
        
        enumAttrValues      = new String[1][2];
        enumAttrValues[0][0]= "yes";
        enumAttrValues[0][1]= "no";
    
        // value validation information
        mixedContent        = Boolean.TRUE; // alternatively this could be null, thus null is interpreted as false
        valueType           = null;
        defaultValue        = null;
        enumValValues       = null;
    }
}


//////////////////////////////////////// Task Language 2.0


/**
 * Here nothing has changed between version 1 and 2 so we just 
 * extend the class representing 1
 */
class DescribeTemplate_2_0 extends DescribeTemplate_1_0 {
    public DescribeTemplate_2_0() {
        super();
    }
}
 
class UsecaseTemplate_2_0 extends UsecaseTemplate_1_0 {

    public UsecaseTemplate_2_0() {
        super();
        
        // attribute validation information
        validAttributes     = new String[15];
        validAttributes[0]  = "name";
        validAttributes[1]  = "application";
        validAttributes[2]  = "appxml";
        validAttributes[3]  = "baseVersion";
        validAttributes[4]  = "connectorVersion";
		validAttributes[5]  = "populationSize";
		validAttributes[6]  = "waitTime";
		validAttributes[7]  = "drivingMetric";
		validAttributes[8]  = "rampMode";
		validAttributes[9]  = "responseTimeMultiplier";
		validAttributes[10] = "rampPeriod";
		validAttributes[11]	= "configurationURI";
		validAttributes[12]	= "editorHint";
		validAttributes[13]	= "runtimeHint";
		validAttributes[14] = "encryptor";
        

        mandatory           = new boolean[15];
        mandatory[0]        = false;
        mandatory[1]        = true;
        mandatory[2]        = false;
        mandatory[3]        = true;
        mandatory[4]        = true;
		mandatory[5]        = false;
		mandatory[6]        = false;
		mandatory[7]        = false;
		mandatory[8]        = false;
		mandatory[9]        = false;
		mandatory[10]       = false;
		mandatory[11]       = false;
		mandatory[12]       = false;
		mandatory[13]       = false;
		mandatory[14]       = false;
    }
}
 
 
class DeclareTemplate_2_0 extends DeclareTemplate_1_0 {
    public DeclareTemplate_2_0() {
        super();
    }
}
 
class ExecuteTemplate_2_0 extends ExecuteTemplate_1_0 {
    public ExecuteTemplate_2_0() {
        super();
        
        // valid child elements
        validChildren       = new Class[7];
        validChildren[0]    = CallElement.class;        
        validChildren[1]    = WaitElement.class;
        validChildren[2]    = TimerElement.class;
        validChildren[3]    = MarkElement.class;
        validChildren[4]    = EmbedElement.class;
        validChildren[5]    = UniqueElement.class;
        validChildren[6]    = CalculationElement.class;

        childCardinality    = new byte[7];
        childCardinality[0] = ElementValidationTemplate.ZERO_OR_MORE;
        childCardinality[1] = ElementValidationTemplate.ZERO_OR_MORE;
        childCardinality[2] = ElementValidationTemplate.ZERO_OR_MORE;
        childCardinality[3] = ElementValidationTemplate.ZERO_OR_MORE;
        childCardinality[4] = ElementValidationTemplate.ZERO_OR_MORE;
        childCardinality[5] = ElementValidationTemplate.ZERO_OR_MORE;
        childCardinality[6] = ElementValidationTemplate.ZERO_OR_MORE;
    }
}

class GroupTemplate_2_0 extends GroupTemplate_1_0 {
    public GroupTemplate_2_0() {
        super();
    }
}

class PickerTemplate_2_0 extends PickerTemplate_1_0 {
    public PickerTemplate_2_0() {
        super();
        
        // valid child elements
        validChildren       = new Class[6];
        validChildren[0]    = DescribeElement.class;
        validChildren[1]    = FixedElement.class;
        validChildren[2]    = IndexElement.class;
        validChildren[3]    = UniformElement.class;
        validChildren[4]    = Task_SequentialElement.class;
        validChildren[5]    = Test_SequentialElement.class;

        childCardinality    = new byte[6];
        childCardinality[0] = ElementValidationTemplate.ONCE_OR_NOT;
        childCardinality[1] = ElementValidationTemplate.ONCE_OR_MORE;
        childCardinality[2] = ElementValidationTemplate.ONCE_OR_MORE;
        childCardinality[3] = ElementValidationTemplate.ONCE_OR_MORE;    
        childCardinality[4] = ElementValidationTemplate.ONCE_OR_MORE;        
        childCardinality[5] = ElementValidationTemplate.ONCE_OR_MORE;                    
    }
}
 
class FixedTemplate_2_0 extends FixedTemplate_1_0 {
    public FixedTemplate_2_0() {
        super();
    }
}

class IndexTemplate_2_0 extends IndexTemplate_1_0 {
    public IndexTemplate_2_0() {
        super();
    }
}

class UniformTemplate_2_0 extends UniformTemplate_1_0 {
    public UniformTemplate_2_0() {
        super();
    }
}

class Task_SequentialTemplate_2_0 extends ElementValidationTemplate {

    public Task_SequentialTemplate_2_0() {
        super(); 
        
        // the described element/class
        describedClass = Test_SequentialElement.class;

        // valid child elements
        validChildren       = new Class[1];
        validChildren[0]    = DescribeElement.class;

        childCardinality    = new byte[1];
        childCardinality[0] = ElementValidationTemplate.ONCE_OR_NOT;

        // attribute validation information
        validAttributes     = new String[1];
        validAttributes[0]  = "wraps";
        
        mandatory           = new boolean[1];
        mandatory[0]        = false;
        
        defaultValues       = new String[1];
        defaultValues[0]    = "no";
        
        attributeTypes      = null;
        
        enumAttrValues      = new String[1][2];
        enumAttrValues[0][0]= "yes";
        enumAttrValues[0][1]= "no";
    
        // value validation information
        mixedContent        = Boolean.FALSE; // alternatively this could be null, thus null is interpreted as false
        valueType           = null;
        defaultValue        = null;
        enumValValues       = null;
    }
}

class Test_SequentialTemplate_2_0 extends ElementValidationTemplate {

    public Test_SequentialTemplate_2_0() {
        super(); 
        
        // the described element/class
        describedClass = Test_SequentialElement.class;

        // valid child elements
        validChildren       = new Class[1];
        validChildren[0]    = DescribeElement.class;

        childCardinality    = new byte[1];
        childCardinality[0] = ElementValidationTemplate.ONCE_OR_NOT;

        // attribute validation information
        validAttributes     = new String[1];
        validAttributes[0]  = "wraps";
        
        mandatory           = new boolean[1];
        mandatory[0]        = false;
        
        defaultValues       = new String[1];
        defaultValues[0]    = "no";
        
        attributeTypes      = null;
        
        enumAttrValues      = new String[1][2];
        enumAttrValues[0][0]= "yes";
        enumAttrValues[0][1]= "no";
    
        // value validation information
        mixedContent        = Boolean.FALSE; // alternatively this could be null, thus null is interpreted as false
        valueType           = null;
        defaultValue        = null;
        enumValValues       = null;
    }
}

class ParameterTemplate_2_0 extends ParameterTemplate_1_0 {
    public ParameterTemplate_2_0() {
        super();
        
        // valid child elements
        validChildren       = new Class[3];
        validChildren[0]    = DescribeElement.class;
        validChildren[1]    = SampledElement.class;
        validChildren[2]    = VariantElement.class;
        
        childCardinality    = new byte[3];
        childCardinality[0] = ElementValidationTemplate.ONCE_OR_NOT;
        childCardinality[1] = ElementValidationTemplate.ONCE_ONLY;
        childCardinality[2] = ElementValidationTemplate.ZERO_OR_MORE;
    
        // attribute validation information
        validAttributes     = new String[6];
        validAttributes[0]  = "name";
        validAttributes[1]  = "group";
        validAttributes[2]  = "type";
        validAttributes[3]  = "context";
        validAttributes[4]  = "variable";
        validAttributes[5]  = "length";

        mandatory           = new boolean[6];
        mandatory[0]        = true;
        mandatory[1]        = false;
        mandatory[2]        = true;
        mandatory[3]        = false;
        mandatory[4]        = false;
        mandatory[5]        = false;
        
        defaultValues       = new String[6];
        defaultValues[4]    = "no";
        
        
        attributeTypes      = null;
        
        enumAttrValues      = new String[6][10];
        /*
        enumAttrValues[2][0]= "byte";
        enumAttrValues[2][1]= "short";
        enumAttrValues[2][2]= "int";
        enumAttrValues[2][3]= "long";
        enumAttrValues[2][4]= "float";
        enumAttrValues[2][5]= "double";
        enumAttrValues[2][6]= "string";
        enumAttrValues[2][7]= "block";
        enumAttrValues[2][8]= "opaque";
        enumAttrValues[2][9]= "context";
        */
        enumAttrValues[4][0]= "yes";
        enumAttrValues[4][1]= "no";

        // value validation information
        mixedContent        = Boolean.FALSE; // alternatively this could be null, thus null is interpreted as false
        valueType           = null;
        defaultValue        = null;
        enumValValues       = null;
    }
}

class SampledTemplate_2_0 extends SampledTemplate_1_0 {
    public SampledTemplate_2_0() {
        super();
        
        // valid child elements
        validChildren       = new Class[1];
        validChildren[0]    = ComplexFieldElement.class;
        
        childCardinality    = new byte[1];
        childCardinality[0] = ElementValidationTemplate.ZERO_OR_MORE;

        // attribute validation information
        validAttributes     = new String[1];
        validAttributes[0]  = "intent";
        
        mandatory           = new boolean[1];
        mandatory[0]        = false;
        
        defaultValues       = new String[1];
        defaultValues[0]    = "in";
        
        attributeTypes      = null;
        
        enumAttrValues      = new String[1][2];
        enumAttrValues[0][0]= "in";
        enumAttrValues[0][1]= "out";
    
        // value validation information
        mixedContent        = Boolean.TRUE; // alternatively this could be null, thus null is interpreted as false
        valueType           = null;
        defaultValue        = null;
        enumValValues       = null;
    }
}

class VariantTemplate_2_0 extends VariantTemplate_1_0 {
    public VariantTemplate_2_0() {
        super();
        
        // valid child elements
        validChildren       = new Class[1];
        validChildren[0]    = ComplexFieldElement.class;
        
        childCardinality    = new byte[1];
        childCardinality[0] = ElementValidationTemplate.ZERO_OR_MORE;
    }
}


class CallTemplate_2_0 extends CallTemplate_1_0 {

    public CallTemplate_2_0() {
        super();
        
        int ATTRIBUTES_SIZE = 8;
        // attribute validation information
        validAttributes     = new String[ ATTRIBUTES_SIZE ];
        validAttributes[0]  = "procedure";
        validAttributes[1]  = "duration";
        validAttributes[2]  = "return";
        validAttributes[3]  = "startTime";
        validAttributes[4]  = "endTime";
        validAttributes[5]	= "class";
        validAttributes[6]	= "function";
        validAttributes[7]	= "signature";

        mandatory           = new boolean[ ATTRIBUTES_SIZE ];
        mandatory[0]        = true;
        mandatory[1]        = false;
        mandatory[2]        = false;
        mandatory[3]        = false;
        mandatory[4]        = false;
        mandatory[5]        = false;
        mandatory[6]        = false;
        mandatory[7]        = false;
      
        defaultValues       = new String[ ATTRIBUTES_SIZE ];
        defaultValues[2]    = "0";
  
    }
}

class DataTemplate_2_0 extends DataTemplate_1_0 {

    public DataTemplate_2_0() {
        super();
        
        // attribute validation information
        validAttributes     = new String[3];
        validAttributes[0]  = "argument";
        validAttributes[1]  = "name";
        validAttributes[2]  = "type";

        mandatory           = new boolean[3];
        mandatory[0]        = false;
        mandatory[1]        = false;
        mandatory[2]        = false;
    }
}

class InTemplate_2_0 extends InTemplate_1_0 {

    public InTemplate_2_0() {
        super();
        
        // valid child elements
        validChildren       = new Class[2];
        validChildren[0]    = StringElement.class;
        validChildren[1]    = ComplexFieldElement.class;

        childCardinality    = new byte[2];
        childCardinality[0] = ElementValidationTemplate.ZERO_OR_MORE;
        childCardinality[1] = ElementValidationTemplate.ZERO_OR_MORE;
    }
}

class OutTemplate_2_0 extends OutTemplate_1_0 {

    public OutTemplate_2_0() {
        super();
        
        // valid child elements
        validChildren       = new Class[2];
        validChildren[0]    = StringElement.class;
        validChildren[1]    = ComplexFieldElement.class;

        childCardinality    = new byte[2];
        childCardinality[0] = ElementValidationTemplate.ZERO_OR_MORE;
        childCardinality[1] = ElementValidationTemplate.ZERO_OR_MORE;
    }
}
 
class WaitTemplate_2_0 extends WaitTemplate_1_0 {

    public WaitTemplate_2_0() {
        super();
        
        // attribute validation information
        validAttributes     = new String[3];
        validAttributes[0]  = "duration";
        validAttributes[1]  = "type";
        validAttributes[2]  = "parameter";

        mandatory           = new boolean[3];
        mandatory[0]        = true;
        mandatory[1]        = false;
        mandatory[2]        = false;

        defaultValues       = new String[3];
        defaultValues[1]    = "human";
        
        attributeTypes      = null;
        
        enumAttrValues      = new String[3][3];
        enumAttrValues[1][0]= "human";
        enumAttrValues[1][1]= "machine";
    }
}


class MarkTemplate_2_0 extends MarkTemplate_1_0 {
    public MarkTemplate_2_0() {
        super();
    }
}

class TimerTemplate_2_0 extends TimerTemplate_1_0 {
    public TimerTemplate_2_0() {
        super();
    }
}

class EmbedTemplate_2_0 extends EmbedTemplate_1_0 {
    public EmbedTemplate_2_0() {
        super();
    }
}


/////////////////CONTINUE HERE WITH NEW ONES ........


class CalculationTemplate_2_0 extends ElementValidationTemplate {

    public CalculationTemplate_2_0() {
        super();
        
        // the described element/class
        describedClass = CalculationElement.class;

        // valid child elements
        validChildren       = new Class[2];
        validChildren[0]    = ItemElement.class;
        validChildren[1]    = OperatorElement.class;

        childCardinality    = new byte[2];
        childCardinality[0] = ElementValidationTemplate.ONCE_OR_MORE;
        childCardinality[1] = ElementValidationTemplate.ONCE_OR_MORE;

        // attribute validation information
        validAttributes     = new String[1];
        validAttributes[0]  = "parameter";

        mandatory           = new boolean[1];
        mandatory[0]        = false;

        defaultValues       = null;
        
        attributeTypes      = null;
        
        enumAttrValues      = null;
    
        // value validation information
        mixedContent        = Boolean.FALSE; // alternatively this could be null, thus null is interpreted as false
        valueType           = null;
        defaultValue        = null;
        enumValValues       = null;
    }
}


class ItemTemplate_2_0 extends ElementValidationTemplate {

    public ItemTemplate_2_0() {
        super();
        
        // the described element/class
        describedClass = ItemElement.class;

        // valid child elements
        validChildren       = null;

        childCardinality    = null;

        // attribute validation information
        validAttributes     = new String[1];
        validAttributes[0]  = "parameter";

        mandatory           = new boolean[1];
        mandatory[0]        = false;

        defaultValues       = null;
        
        attributeTypes      = null;
        
        enumAttrValues      = null;
    
        // value validation information
        mixedContent        = Boolean.TRUE; // alternatively this could be null, thus null is interpreted as false
        valueType           = null;
        defaultValue        = null;
        enumValValues       = null;
    }
}


class OperatorTemplate_2_0 extends ElementValidationTemplate {

    public OperatorTemplate_2_0() {
        super();
        
        // the described element/class
        describedClass = OperatorElement.class;

        // valid child elements
        validChildren       = new Class[2];
        validChildren[0]    = ItemElement.class;
        validChildren[1]    = OperatorElement.class;

        childCardinality    = new byte[2];
        childCardinality[0] = ElementValidationTemplate.ONCE_OR_MORE;
        childCardinality[1] = ElementValidationTemplate.ONCE_OR_MORE;

        // attribute validation information
        validAttributes     = new String[1];
        validAttributes[0]  = "type";

        mandatory           = new boolean[1];
        mandatory[0]        = true;

        defaultValues       = null;
        
        attributeTypes      = null;
        
        enumAttrValues      = new String[1][4];
        enumAttrValues[0][0]   = "add";
        enumAttrValues[0][1]   = "substract";
        enumAttrValues[0][2]   = "multiply";
        enumAttrValues[0][3]   = "divide";
    
        // value validation information
        mixedContent        = Boolean.FALSE; // alternatively this could be null, thus null is interpreted as false
        valueType           = null;
        defaultValue        = null;
        enumValValues       = null;
    }
}

class UniqueTemplate_2_0 extends ElementValidationTemplate {

    public UniqueTemplate_2_0() {
        super();
        
        // the described element/class
        describedClass = UniqueElement.class;

        // valid child elements
        validChildren       = null;

        childCardinality    = null;

        // attribute validation information
        validAttributes     = new String[1];
        validAttributes[0]  = "parameter";

        mandatory           = new boolean[1];
        mandatory[0]        = true;

        defaultValues       = null;
        
        attributeTypes      = null;
        
        enumAttrValues      = null;
    
        // value validation information
        mixedContent        = Boolean.FALSE; // alternatively this could be null, thus null is interpreted as false
        valueType           = null;
        defaultValue        = null;
        enumValValues       = null;
    }
}


class StringTemplate_2_0 extends ElementValidationTemplate {

    public StringTemplate_2_0() {
        super();
        
        // the described element/class
        describedClass = StringElement.class;

        // valid child elements
        validChildren       = null;

        childCardinality    = null;

        // attribute validation information
        validAttributes     = new String[2];
        validAttributes[0]  = "parameter";
        validAttributes[1]  = "type";

        mandatory           = new boolean[2];
        mandatory[0]        = false;
        mandatory[1]        = false;

        defaultValues       = null;
        
        attributeTypes      = null;
        
        enumAttrValues      = null;
    
        // value validation information
        mixedContent        = Boolean.TRUE; // alternatively this could be null, thus null is interpreted as false
        valueType           = null;
        defaultValue        = null;
        enumValValues       = null;
    }
}


class ComplexFieldTemplate_2_0 extends ElementValidationTemplate {

    public ComplexFieldTemplate_2_0() {
        super();
        
        // the described element/class
        describedClass = null; // special case since this could be anything

        // valid child elements
        validChildren       = new Class[2];
        validChildren[0]    = ComplexFieldElement.class;
        validChildren[1]    = StringElement.class;

        childCardinality    = new byte[2];
        childCardinality[0] = ElementValidationTemplate.ZERO_OR_MORE;
        childCardinality[1] = ElementValidationTemplate.ZERO_OR_MORE;

        // attribute validation information
        validAttributes     = new String[2];
        validAttributes[0]  = "parameter";
        validAttributes[1]  = "type";

        mandatory           = new boolean[2];
        mandatory[0]        = false;
        mandatory[1]        = true;

        defaultValues       = null;
        
        attributeTypes      = null;
        
        enumAttrValues      = null;
    
        // value validation information
        mixedContent        = Boolean.TRUE; // alternatively this could be null, thus null is interpreted as false
        valueType           = null;
        defaultValue        = null;
        enumValValues       = null;
    }
}



/////////////////////////////////////////////////////////////////////////////////////
/*
DESIGN OPTIONS
--------------
option 1)   have a class for each element and each version (i.e. InvokeTemplate_1_0); 
            create an instance when the element is requested the first time and then 
            return it with the getValidationTemplate method; ValidationTemplate has 
            methods to access these fields (i.e. getValidChildren());
            
option 2)   have one big class for each version (i.e. Template) and have fields for
            each element, version and property (i.e. invoke_1_0_validChildren, etc);
            create exactly one instance of ValidationTemplate and set the 
            properties according to the element and version; then return it;
            
discussion: option 1 seems easier to maintain since it structures the information
            nicely; it does however create at least one object for each element to 
            be validated; the number will however be relatively small;
            option 2 creates fewer objects and instead updates the returned object 
            for every invocation; however discovering the appropriate fields requires
            longish conditional statements; this seems less efficent
            
conclusion: option 1 will be implemented; a later conversion is possible; the public 
            API is not affected since the validation process is hidden from the client 
            programmer

*/
