package com.scapatech.sdom.app;


import com.scapatech.sdom.utils.version.tasklang.Versions;
import com.scapatech.sdom.validate.ElementValidationTemplate;
import com.scapatech.sdom.validate.ValidatorException;



public class AppValidationTemplate {
    // TASK LANGUAGE 1.0 /////////////////--------------------------
    private static ElementValidationTemplate describe_1_0       = new DescribeTemplate_1_0();
    private static ElementValidationTemplate invoke_1_0         = new InvokeTemplate_1_0();
    private static ElementValidationTemplate application_1_0    = new ApplicationTemplate_1_0();
    private static ElementValidationTemplate collator_1_0       = new CollatorTemplate_1_0();
    private static ElementValidationTemplate mediator_1_0       = new MediatorTemplate_1_0();
    private static ElementValidationTemplate parameter_1_0      = new ParameterTemplate_1_0();
    private static ElementValidationTemplate context_1_0        = new ContextTemplate_1_0();
    private static ElementValidationTemplate procedure_1_0      = new ProcedureTemplate_1_0();
    private static ElementValidationTemplate argument_1_0       = new ArgumentTemplate_1_0();
    private static ElementValidationTemplate message_1_0        = new MessageTemplate_1_0();
    
    
    // TASK LANGUAGE 2.0 /////////////////--------------------------
    private static ElementValidationTemplate describe_2_0       = new DescribeTemplate_2_0();
    private static ElementValidationTemplate invoke_2_0         = new InvokeTemplate_2_0();
    private static ElementValidationTemplate invoke2_2_0		= new Invoke2Template_2_0();
    private static ElementValidationTemplate category2_2_0		= new CategoryTemplate_2_0();
    private static ElementValidationTemplate member2_2_0		= new MemberTemplate_2_0();
    private static ElementValidationTemplate application_2_0    = new ApplicationTemplate_2_0();
    private static ElementValidationTemplate collator_2_0       = new CollatorTemplate_2_0();
    private static ElementValidationTemplate mediator_2_0       = new MediatorTemplate_2_0();
    private static ElementValidationTemplate collator_ref_2_0   = new CollatorRefTemplate_2_0();
    private static ElementValidationTemplate mediator_ref_2_0   = new MediatorRefTemplate_2_0();
    private static ElementValidationTemplate ui_node_2_0		= new UINode_2_0();
    private static ElementValidationTemplate parameter_2_0      = new ParameterTemplate_2_0();
    private static ElementValidationTemplate context_2_0        = new ContextTemplate_2_0();
    private static ElementValidationTemplate procedure_2_0      = new ProcedureTemplate_2_0();
    private static ElementValidationTemplate argument_2_0       = new ArgumentTemplate_2_0();
    private static ElementValidationTemplate message_2_0        = new MessageTemplate_2_0();
    private static ElementValidationTemplate converter_2_0      = new ConverterTemplate_2_0();
    private static ElementValidationTemplate information_2_0    = new InformationTemplate_2_0();
    private static ElementValidationTemplate identifier_2_0     = new IdentifierTemplate_2_0();
    private static ElementValidationTemplate primitive_2_0      = new PrimitiveTemplate_2_0();
    private static ElementValidationTemplate complex_2_0        = new ComplexTemplate_2_0();
    private static ElementValidationTemplate minValue_2_0       = new MinValueTemplate_2_0();
    private static ElementValidationTemplate maxValue_2_0       = new MaxValueTemplate_2_0();
    private static ElementValidationTemplate enum_2_0           = new EnumTemplate_2_0();
    private static ElementValidationTemplate fixed_2_0          = new FixedTemplate_2_0();
    private static ElementValidationTemplate field_2_0          = new FieldTemplate_2_0();
    private static ElementValidationTemplate deprecated_2_0     = new DeprecatedTemplate_2_0();
    
    static ElementValidationTemplate getValidationTemplate(AppElement e, short version) throws ValidatorException {
        if (version == Versions.V1_0) {
           return getValidationTemplate_1_0(e);
        } else if (version == Versions.V2_0) {
           return getValidationTemplate_2_0(e); 
        } else {
           throw new ValidatorException("Unsupported version: no templates available.");   
        }
    }   
    
    
    private static ElementValidationTemplate getValidationTemplate_1_0(AppElement e) 
                                                             throws ValidatorException {
        Class c = e.getClass();
        
        if (c == DescribeElement.class) {
           return describe_1_0;  
        } else if (c == ApplicationElement.class) {
           return application_1_0;
        } else if (c == InvokeElement.class) {
           return invoke_1_0;  
        } else if (c == CollatorElement.class) {
           return collator_1_0;   
        } else if (c == MediatorElement.class) {
           return mediator_1_0;   
        } else if (c == ParameterElement.class) {
           return parameter_1_0;   
        } else if (c == ContextElement.class) {
           return context_1_0;   
        } else if (c == ProcedureElement.class) {
           return procedure_1_0;   
        } else if (c == ArgumentElement.class) {
           return argument_1_0;   
        } else if (c == MessageElement.class) {
           return message_1_0; 
        } else {
           throw new ValidatorException("Unknown element: no validation template available for ...");    
        }
    }

    
    private static ElementValidationTemplate getValidationTemplate_2_0(AppElement e) 
                                                             throws ValidatorException {
        Class c = e.getClass();
        
        if (c == DescribeElement.class) {
           return describe_2_0;  
        } else if (c == ApplicationElement.class) {
           return application_2_0;
        } else if (c == InvokeElement.class) {
           return invoke_2_0;  
        } else if (c == Invoke2Element.class) {
            return invoke2_2_0;  
        } else if (c == CategoryElement.class) {
            return category2_2_0;  
        } else if (c == MemberElement.class) {
            return member2_2_0;  
        } else if (c == DeprecatedElement.class) {
            return deprecated_2_0;  
        } else if (c == CollatorElement.class) {
           return collator_2_0;   
        } else if (c == MediatorElement.class) {
           return mediator_2_0;   
        } else if (c == CollatorRefElement.class) {
            return collator_ref_2_0;   
         } else if (c == MediatorRefElement.class) {
            return mediator_ref_2_0;   
        } else if (c == UINodeElement.class) {
            return ui_node_2_0;   
        } else if (c == ParameterElement.class) {
           return parameter_2_0;   
        } else if (c == ContextElement.class) {
           return context_2_0;   
        } else if (c == ProcedureElement.class) {
           return procedure_2_0;   
        } else if (c == ArgumentElement.class) {
           return argument_2_0;   
        } else if (c == MessageElement.class) {
           return message_2_0;   
        } else if (c == ConverterElement.class) {
           return converter_2_0;   
        } else if (c == InformationElement.class) {
           return information_2_0;   
        } else if (c == IdentifierElement.class) {
           return identifier_2_0;   
        } else if (c == PrimitiveElement.class) {
           return primitive_2_0;   
        } else if (c == ComplexElement.class) {
           return complex_2_0;   
        } else if (c == MinValueElement.class) {
           return minValue_2_0;   
        } else if (c == MaxValueElement.class) {
           return maxValue_2_0;   
        } else if (c == EnumElement.class) {
           return enum_2_0;   
        } else if (c == FixedElement.class) {
           return fixed_2_0;   
        } else if (c == FieldElement.class) {
           return field_2_0;   
        } else {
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
        ElementValidationTemplate[] templates = new ElementValidationTemplate[10];
        
        templates[0] = describe_1_0;  
        templates[1] = application_1_0;
        templates[2] = invoke_1_0;
        templates[3] = collator_1_0;   
        templates[4] = mediator_1_0;   
        templates[5] = parameter_1_0;   
        templates[6] = context_1_0;   
        templates[7] = procedure_1_0;   
        templates[8] = argument_1_0;   
        templates[9] = message_1_0;
        
        return templates; 
    }

    
    private static ElementValidationTemplate[] getTemplates_2_0() {
        ElementValidationTemplate[] templates = new ElementValidationTemplate[22];

        templates[0] = describe_2_0;  
        templates[1] = application_2_0;
        templates[2] = invoke_2_0;
        templates[3] = invoke2_2_0;  
        templates[4] = collator_2_0;   
        templates[5] = mediator_2_0;
        templates[6] = ui_node_2_0;
        templates[7] = parameter_2_0;   
        templates[8] = context_2_0;   
        templates[9] = procedure_2_0;   
        templates[10] = argument_2_0;   
        templates[11] = message_2_0;   
        templates[12] = converter_2_0;   
        templates[13] = information_2_0;   
        templates[14] = identifier_2_0;   
        templates[15] = primitive_2_0;   
        templates[16] = complex_2_0;   
        templates[17] = minValue_2_0;   
        templates[18] = maxValue_2_0;   
        templates[19] = enum_2_0;   
        templates[20] = fixed_2_0;   
        templates[21] = field_2_0;  
        
        return templates; 
    }

} 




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

class ApplicationTemplate_1_0 extends ElementValidationTemplate {

    public ApplicationTemplate_1_0() {
        super();
        
        // the described element/class
        describedClass = ApplicationElement.class;
        
        // valid child elements
        validChildren       = new Class[5];
        validChildren[0]    = DescribeElement.class;
        validChildren[1]    = InvokeElement.class;
        validChildren[2]    = ContextElement.class;
        validChildren[3]    = ProcedureElement.class;
        validChildren[4]    = MessageElement.class;

        childCardinality    = new byte[5];
        childCardinality[0] = ElementValidationTemplate.ONCE_OR_NOT;
        childCardinality[1] = ElementValidationTemplate.ZERO_OR_MORE;
        childCardinality[2] = ElementValidationTemplate.ZERO_OR_MORE;
        childCardinality[3] = ElementValidationTemplate.ZERO_OR_MORE;
        childCardinality[4] = ElementValidationTemplate.ZERO_OR_MORE;
        
        // attribute validation information
        validAttributes     = new String[5];
        validAttributes[0]  = "name";
        validAttributes[1]  = "image";
        validAttributes[2]  = "view";
        
        mandatory           = new boolean[5];
        mandatory[0]        = true;
        mandatory[1]        = true;
        mandatory[2]        = true;
        
        defaultValues       = new String[5];
        defaultValues[0]    = null;
        defaultValues[1]    = null;
        defaultValues[2]    = "standard";
        
        attributeTypes      = null;
        
        enumAttrValues      = new String[5][2];
        /* all unreferenced values are null*/
        enumAttrValues[2][0]= "standard";
        enumAttrValues[2][1]= "expert";
    
        // value validation information
        mixedContent        = Boolean.FALSE; // alternatively this could be null, thus null is interpreted as false
        valueType           = null;
        defaultValue        = null;
        enumValValues       = null;
    }
}


class InvokeTemplate_1_0 extends ElementValidationTemplate {

    public InvokeTemplate_1_0() {
        super();
        
        // the described element/class
        describedClass = InvokeElement.class;

        // valid child elements
        validChildren       = new Class[5];
        validChildren[0]    = DescribeElement.class;
        validChildren[1]    = CollatorElement.class;
        validChildren[2]    = MediatorElement.class;
        validChildren[3]    = CollatorRefElement.class;
        validChildren[4]    = MediatorRefElement.class;
        
        childCardinality    = new byte[5];
        childCardinality[0] = ElementValidationTemplate.ONCE_OR_NOT;
        childCardinality[1] = ElementValidationTemplate.ZERO_OR_MORE;
        childCardinality[2] = ElementValidationTemplate.ZERO_OR_MORE;
        childCardinality[3] = ElementValidationTemplate.ZERO_OR_MORE;
        childCardinality[4] = ElementValidationTemplate.ZERO_OR_MORE;
    
        // attribute validation information
        validAttributes     = new String[5];
        validAttributes[0]  = "name";
        validAttributes[1]  = "public";        
        validAttributes[2]  = "image";
        validAttributes[3]  = "detail";
        validAttributes[4]	= "license";
        
        mandatory           = new boolean[5];
        mandatory[0]        = true;
        mandatory[1]        = false;
        mandatory[2]        = true;
        mandatory[3]        = true;
        mandatory[4]        = false;
        
        
        defaultValues       = new String[5];
        defaultValues[0]    = null;
        defaultValues[1]    = "true";
        defaultValues[2]    = null;
        defaultValues[3]    = "expert";
        defaultValues[4]    = null;
        
        attributeTypes      = null;
        
        enumAttrValues      = new String[5][2];
        
        enumAttrValues[1][0]= "true";
        enumAttrValues[1][1]= "false";
        
        /* all unreferenced values are null*/
        enumAttrValues[3][0]= "standard";
        enumAttrValues[3][1]= "expert";

        // value validation information
        mixedContent        = Boolean.FALSE; // alternatively this could be null, thus null is interpreted as false
        valueType           = null;
        defaultValue        = null;
        enumValValues       = null;
    }
}

class Invoke2Template_2_0 extends ElementValidationTemplate {

    public Invoke2Template_2_0() {
        super();
        
        // the described element/class
        describedClass = InvokeElement.class;

        // valid child elements
        validChildren       = new Class[2];
        validChildren[0]    = DescribeElement.class;
        validChildren[1]    = UINodeElement.class;
        
        childCardinality    = new byte[2];
        childCardinality[0] = ElementValidationTemplate.ONCE_OR_NOT;
        childCardinality[1] = ElementValidationTemplate.ZERO_OR_MORE;
    
        // attribute validation information
        validAttributes     = new String[4];
        validAttributes[0]  = "name";
        validAttributes[1]  = "public";
        validAttributes[2]  = "image";
        validAttributes[3]  = "class";
        
        mandatory           = new boolean[4];
        mandatory[0]        = true;
        mandatory[1]        = false;
        mandatory[2]        = true;
        mandatory[3]        = true;
        
        defaultValues       = new String[4];
        defaultValues[0]    = null;
        defaultValues[1]    = "true";
        defaultValues[2]    = null;
        defaultValues[3]    = null;
        
        attributeTypes      = null;
        
        enumAttrValues      = new String[4][2];
        
        enumAttrValues[1][0]= "true";
        enumAttrValues[1][1]= "false";

        // value validation information
        mixedContent        = Boolean.FALSE; // alternatively this could be null, thus null is interpreted as false
        valueType           = null;
        defaultValue        = null;
        enumValValues       = null;
    }
}

class CategoryTemplate_2_0 extends ElementValidationTemplate {

    public CategoryTemplate_2_0() {
        super();
        
        // the described element/class
        describedClass = CategoryElement.class;

        // valid child elements
        validChildren       = new Class[2];
        validChildren[0]    = DescribeElement.class;
        validChildren[1]    = DeprecatedElement.class;
        
        childCardinality    = new byte[2];
        childCardinality[0] = ElementValidationTemplate.ZERO_OR_MORE;
        childCardinality[1] = ElementValidationTemplate.ONCE_OR_NOT;
    
        // attribute validation information
        validAttributes     = new String[3];
        validAttributes[0]  = "id";
        validAttributes[1]  = "name";
        validAttributes[2]  = "parent";
        
        mandatory           = new boolean[3];
        mandatory[0]        = true;
        mandatory[1]        = true;
        mandatory[2]        = false;
        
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

class MemberTemplate_2_0 extends ElementValidationTemplate {

    public MemberTemplate_2_0() {
        super();
        
        // the described element/class
        describedClass = MemberElement.class;

        // valid child elements
        validChildren       = new Class[1];
        validChildren[0]    = DescribeElement.class;
        
        childCardinality    = new byte[1];
        childCardinality[0] = ElementValidationTemplate.ZERO_OR_MORE;
    
        // attribute validation information
        validAttributes     = new String[1];
        validAttributes[0]  = "category";
        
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

class CollatorTemplate_1_0 extends ElementValidationTemplate {

    public CollatorTemplate_1_0() {
        super();
        
        // the described element/class
        describedClass = CollatorElement.class;

        // valid child elements
        validChildren       = new Class[2];
        validChildren[0]    = DescribeElement.class;
        validChildren[1]    = ParameterElement.class;
        
        childCardinality    = new byte[2];
        childCardinality[0] = ElementValidationTemplate.ZERO_OR_MORE;
        childCardinality[1] = ElementValidationTemplate.ZERO_OR_MORE;

        validAttributes     = new String[]{"name", "id", "class"};
        
        mandatory           = new boolean[]{false, false, true};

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


class MediatorTemplate_1_0 extends ElementValidationTemplate {

    public MediatorTemplate_1_0() {
        super();
        
        // the described element/class
        describedClass = MediatorElement.class;

        // valid child elements
        validChildren       = new Class[2];
        validChildren[0]    = DescribeElement.class;
        validChildren[1]    = ParameterElement.class;

        childCardinality    = new byte[2];
        childCardinality[0] = ElementValidationTemplate.ZERO_OR_MORE;
        childCardinality[1] = ElementValidationTemplate.ZERO_OR_MORE;

        // attribute validation information
        validAttributes     = new String[]{"name", "id", "class"};
        
        mandatory           = new boolean[]{false, false, true};
        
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

class CollatorRefTemplate_2_0 extends ElementValidationTemplate {

    public CollatorRefTemplate_2_0()
    {
        super();
        
        // the described element/class
        describedClass = CollatorRefElement.class;

        // valid child elements
        validChildren       = null;
        
        // attribute validation information
        validAttributes     = new String[1];
        validAttributes[0]  = "collator";
        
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

class MediatorRefTemplate_2_0 extends ElementValidationTemplate
{

    public MediatorRefTemplate_2_0()
    {
        super();
        
        // the described element/class
        describedClass = MediatorRefElement.class;

        // valid child elements
        validChildren       = null;
        
        // attribute validation information
        validAttributes     = new String[1];
        validAttributes[0]  = "mediator";
        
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

class ParameterTemplate_1_0 extends ElementValidationTemplate {

    public ParameterTemplate_1_0() {
        super();
        
        // the described element/class
        describedClass = ParameterElement.class;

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
        mixedContent        = Boolean.TRUE; // alternatively this could be null, null is interpreted as false
        valueType           = null;
        defaultValue        = null;
        enumValValues       = null;
    }
}


class ContextTemplate_1_0 extends ElementValidationTemplate {

    public ContextTemplate_1_0() {
        super();
        
        // the described element/class
        describedClass = ContextElement.class;

        // valid child elements
        validChildren       = new Class[1];
        validChildren[0]    = DescribeElement.class;

        childCardinality    = new byte[1];
        childCardinality[0] = ElementValidationTemplate.ONCE_OR_NOT;

        // attribute validation information
        validAttributes     = new String[5];
        validAttributes[0]  = "name";
        validAttributes[1]  = "type";
        validAttributes[2]  = "option";
        validAttributes[3]  = "rewriter";
        validAttributes[4]  = "password";
        

        mandatory           = new boolean[5];
        mandatory[0]        = true;
        mandatory[1]        = true;
        mandatory[2]        = false;
        mandatory[3]        = false;
        mandatory[4]        = false;
        
        defaultValues       = new String[5];
        defaultValues[2]    = "none";
        defaultValues[4]    = "no";
        
        
        attributeTypes      = null;
        
        enumAttrValues      = new String[5][9];
        enumAttrValues[1][0]= "byte";
        enumAttrValues[1][1]= "short";
        enumAttrValues[1][2]= "int";
        enumAttrValues[1][3]= "long";
        enumAttrValues[1][4]= "float";
        enumAttrValues[1][5]= "double";
        enumAttrValues[1][6]= "string";
        enumAttrValues[1][7]= "block";
        enumAttrValues[1][8]= "opaque";
        enumAttrValues[2][0]= "none";
        enumAttrValues[2][1]= "rewriter";
        enumAttrValues[4][0]= "yes";
        enumAttrValues[4][1]= "no";

        // value validation information
        mixedContent        = Boolean.FALSE; // alternatively this could be null, thus null is interpreted as false
        valueType           = null;
        defaultValue        = null;
        enumValValues       = null;
    }
}

class ProcedureTemplate_1_0 extends ElementValidationTemplate {

    public ProcedureTemplate_1_0() {
        super();
        
        // the described element/class
        describedClass = ProcedureElement.class;

        // valid child elements
        validChildren       = new Class[2];
        validChildren[0]    = DescribeElement.class;
        validChildren[1]    = ArgumentElement.class;

        childCardinality    = new byte[2];
        childCardinality[0] = ElementValidationTemplate.ONCE_OR_NOT;
        childCardinality[1] = ElementValidationTemplate.ZERO_OR_MORE;

        // attribute validation information
        validAttributes     = new String[5];
        validAttributes[0]  = "name";
        validAttributes[1]  = "method";
        validAttributes[2]  = "prefer";
        validAttributes[3]  = "detail";
        validAttributes[4]  = "foreground";
        

        mandatory           = new boolean[5];
        mandatory[0]        = true;
        mandatory[1]        = true;
        mandatory[2]        = false;
        mandatory[3]        = false;
        mandatory[4]        = false;
        
        defaultValues       = new String[5];
        defaultValues[2]    = "rep";
        defaultValues[3]    = "expert";
        defaultValues[4]    = "false";
        
        attributeTypes      = null;
        
        enumAttrValues      = new String[5][3];
        enumAttrValues[2][0]= "ini";
        enumAttrValues[2][1]= "rep";
        enumAttrValues[2][2]= "fin";
        
        enumAttrValues[3][0]= "expert";
        enumAttrValues[3][1]= "standard";
        
        enumAttrValues[4][0]= "true";
        enumAttrValues[4][1]= "false";

        // value validation information
        mixedContent        = Boolean.FALSE; // alternatively this could be null, thus null is interpreted as false
        valueType           = null;
        defaultValue        = null;
        enumValValues       = null;
    }
}


class ArgumentTemplate_1_0 extends ElementValidationTemplate {

    public ArgumentTemplate_1_0() {
        super();
        
        // the described element/class
        describedClass = ArgumentElement.class;

        // valid child elements
        validChildren       = new Class[1];
        validChildren[0]    = DescribeElement.class;

        childCardinality    = new byte[1];
        childCardinality[0] = ElementValidationTemplate.ONCE_OR_NOT;

        // attribute validation information
        validAttributes     = new String[7];
        validAttributes[0]  = "name";
        validAttributes[1]  = "intent";
        validAttributes[2]  = "type";
        validAttributes[3]  = "context";
        validAttributes[4]  = "detail";
        validAttributes[5]  = "formatter";
        validAttributes[6]  = "password";

        mandatory           = new boolean[7];
        mandatory[0]        = false;
        mandatory[1]        = false;
        mandatory[2]        = false;
        mandatory[3]        = false;
        mandatory[4]        = false;
        mandatory[5]        = false;
        mandatory[6]        = false;
        
        defaultValues       = new String[7];
        defaultValues[1]    = "in";
        defaultValues[2]    = "context";
        defaultValues[4]    = "expert";
        defaultValues[6]    = "no";
        
        
        attributeTypes      = null;
        
        enumAttrValues      = new String[7][10];
        enumAttrValues[1][0]= "in";
        enumAttrValues[1][1]= "out";
        enumAttrValues[1][2]= "inout";
        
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

        enumAttrValues[4][0]= "expert";
        enumAttrValues[4][1]= "standard";
        
        enumAttrValues[6][0]= "yes";
        enumAttrValues[6][1]= "no";

        // value validation information
        mixedContent        = Boolean.FALSE; // alternatively this could be null, thus null is interpreted as false
        valueType           = null;
        defaultValue        = null;
        enumValValues       = null;
    }
}

class MessageTemplate_1_0 extends ElementValidationTemplate {

    public MessageTemplate_1_0() {
        super();
        
        // the described element/class
        describedClass = MessageElement.class;

        // valid child elements
        validChildren       = null;

        childCardinality    = null;

        // attribute validation information
        validAttributes     = new String[1];
        validAttributes[0]  = "name";
        
        mandatory           = new boolean[1];
        mandatory[0]        = true;
        
        defaultValues       = null;
        
        attributeTypes      = null;
        
        enumAttrValues      = null;
    
        // value validation information
        mixedContent        = Boolean.TRUE; // alternatively this could be null, null is interpreted as false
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

class DeprecatedTemplate_2_0 extends ElementValidationTemplate
{
    public DeprecatedTemplate_2_0()
    {
        super();
        // the described element/class
        describedClass = DeprecatedElement.class;
        
        // valid child elements
        validChildren       = null;

        childCardinality    = null;

        // attribute validation information
        int NUMBER_OF_ATTRIBUTES = 1;
        validAttributes     = new String[ NUMBER_OF_ATTRIBUTES ];
        validAttributes[0]  = "noop";
        
        mandatory           = new boolean[ NUMBER_OF_ATTRIBUTES ];
        mandatory[0]        = false;

        defaultValues       = new String[ NUMBER_OF_ATTRIBUTES ];
        defaultValues[0]    = "false";

        attributeTypes      = null;
        
        enumAttrValues      = null;
    
        // value validation information
        mixedContent        = Boolean.TRUE; // alternatively this could be null, thus null is interpreted as false
        valueType           = null;
        defaultValue        = null;
        enumValValues       = null;
    }
}
 
class ApplicationTemplate_2_0 extends ApplicationTemplate_1_0 {

    public ApplicationTemplate_2_0() {
        super();
        
        // valid child elements
        validChildren       = new Class[14];
        validChildren[0]    = DescribeElement.class;
        validChildren[1]    = InvokeElement.class;
        validChildren[2]    = Invoke2Element.class;
        validChildren[3]    = ContextElement.class;
        validChildren[4]    = ProcedureElement.class;
        validChildren[5]    = MessageElement.class;
        validChildren[6]    = ConverterElement.class;
        validChildren[7]    = InformationElement.class;
        validChildren[8]    = PrimitiveElement.class;
        validChildren[9]    = ComplexElement.class;
        validChildren[10]    = CategoryElement.class;
        validChildren[11]    = CollatorElement.class;
        validChildren[12]    = MediatorElement.class;
        validChildren[13]    = DeprecatedElement.class;

        
        childCardinality    = new byte[14];
        childCardinality[0] = ElementValidationTemplate.ONCE_OR_NOT;
        childCardinality[1] = ElementValidationTemplate.ZERO_OR_MORE;
        childCardinality[2] = ElementValidationTemplate.ZERO_OR_MORE;
        childCardinality[3] = ElementValidationTemplate.ZERO_OR_MORE;
        childCardinality[4] = ElementValidationTemplate.ZERO_OR_MORE;
        childCardinality[5] = ElementValidationTemplate.ZERO_OR_MORE;
        childCardinality[6] = ElementValidationTemplate.ONCE_OR_NOT;
        childCardinality[7] = ElementValidationTemplate.ZERO_OR_MORE;
        childCardinality[8] = ElementValidationTemplate.ZERO_OR_MORE;
        childCardinality[9] = ElementValidationTemplate.ZERO_OR_MORE;
        childCardinality[10] = ElementValidationTemplate.ZERO_OR_MORE;
        childCardinality[11] = ElementValidationTemplate.ZERO_OR_MORE;
        childCardinality[12] = ElementValidationTemplate.ZERO_OR_MORE;
        childCardinality[13] = ElementValidationTemplate.ONCE_OR_NOT;

        int NUMBER_OF_ATTRIBUTES = 8;
        // attribute validation information
        validAttributes     = new String[ NUMBER_OF_ATTRIBUTES ];
        validAttributes[0]  = "name";
        validAttributes[1]  = "image";
        validAttributes[2]  = "view";
        validAttributes[3]  = "baseVersion";
        validAttributes[4]  = "connectorVersion";
        validAttributes[5]  = "wrapper";
        validAttributes[6]	= "autoresonate";
        validAttributes[7]	= "connector";
        
        mandatory           = new boolean[ NUMBER_OF_ATTRIBUTES ];
        mandatory[0]        = true;
        mandatory[1]        = true;
        mandatory[2]        = true;
        mandatory[3]        = true;
        mandatory[4]        = true;
        mandatory[5]        = false;
        mandatory[6]		= true;
        mandatory[7]		= false;
        
        defaultValues       = new String[ NUMBER_OF_ATTRIBUTES ];
        defaultValues[0]    = null;
        defaultValues[1]    = null;
        defaultValues[2]    = "standard";
        defaultValues[6]	= "false";
        defaultValues[7]	= null;
        
        attributeTypes      = null;
        
        enumAttrValues      = new String[ NUMBER_OF_ATTRIBUTES ][ 2 ];
        /* all unreferenced values are null*/
        enumAttrValues[2][0]= "standard";
        enumAttrValues[2][1]= "expert";
        enumAttrValues[6][0]= "true";
        enumAttrValues[6][1]= "false";
    
        // value validation information
        mixedContent        = Boolean.FALSE; // alternatively this could be null, thus null is interpreted as false
        valueType           = null;
        defaultValue        = null;
        enumValValues       = null;
    }
}
  
class ConverterTemplate_2_0 extends ElementValidationTemplate {

    public ConverterTemplate_2_0() {
        super();
        
        // the described element/class
        describedClass = ConverterElement.class;

        // valid child elements
        validChildren       = new Class[1];
        validChildren[0]    = DescribeElement.class;

        childCardinality    = new byte[1];
        childCardinality[0] = ElementValidationTemplate.ONCE_OR_NOT;

        // attribute validation information
        validAttributes     = new String[1];
        validAttributes[0]  = "name";
        
        mandatory           = new boolean[1];
        mandatory[0]        = true;
        
        defaultValues       = null;
        
        attributeTypes      = null;
        
        enumAttrValues      = null;
    
        // value validation information
        mixedContent        = Boolean.FALSE; // alternatively this could be null, null is interpreted as false
        valueType           = null;
        defaultValue        = null;
        enumValValues       = null;
    }
}
 
class InformationTemplate_2_0 extends ElementValidationTemplate {

    public InformationTemplate_2_0() {
        super();
        
        // the described element/class
        describedClass = InformationElement.class;

        // valid child elements
        validChildren       = new Class[2];
        validChildren[0]    = DescribeElement.class;
        validChildren[1]    = IdentifierElement.class;

        childCardinality    = new byte[2];
        childCardinality[0] = ElementValidationTemplate.ONCE_OR_NOT;
        childCardinality[1] = ElementValidationTemplate.ONCE_OR_MORE;

        // attribute validation information
        validAttributes     = null;
        
        mandatory           = null;
        
        defaultValues       = null;
        
        attributeTypes      = null;
        
        enumAttrValues      = null;
    
        // value validation information
        mixedContent        = Boolean.FALSE; // alternatively this could be null, null is interpreted as false
        valueType           = null;
        defaultValue        = null;
        enumValValues       = null;
    }
}
 
class IdentifierTemplate_2_0 extends ElementValidationTemplate {

    public IdentifierTemplate_2_0() {
        super();
        
        // the described element/class
        describedClass = IdentifierElement.class;

        // valid child elements
        validChildren       = null;

        childCardinality    = null;

        // attribute validation information
        validAttributes     = new String[1];
        validAttributes[0]  = "type";
        
        mandatory           = new boolean[1];
        mandatory[0]        = true;
        
        defaultValues       = null;
        
        attributeTypes      = null;
        
        enumAttrValues      = new String[1][3];
        enumAttrValues[0][0]= "class";
        enumAttrValues[0][1]= "method";
        enumAttrValues[0][2]= "signature";
    
        // value validation information
        mixedContent        = Boolean.TRUE; // alternatively this could be null, null is interpreted as false
        valueType           = null;
        defaultValue        = null;
        enumValValues       = null;
    }
}
 
 
class InvokeTemplate_2_0 extends InvokeTemplate_1_0 {
    public InvokeTemplate_2_0() {
        super();
    }
}

class CollatorTemplate_2_0 extends CollatorTemplate_1_0 {
    public CollatorTemplate_2_0() {
        super();
    }
}

class MediatorTemplate_2_0 extends MediatorTemplate_1_0 {
    public MediatorTemplate_2_0() {
        super();
    }
}

class ParameterTemplate_2_0 extends ParameterTemplate_1_0 {
    public ParameterTemplate_2_0() {
        super();
    }
}

class UINode_2_0 extends ElementValidationTemplate {

    public UINode_2_0() {
        super();
        
        // the described element/class
        describedClass = UINodeElement.class;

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
        mixedContent        = Boolean.TRUE; // alternatively this could be null, null is interpreted as false
        valueType           = null;
        defaultValue        = null;
        enumValValues       = null;
    }
}

class ContextTemplate_2_0 extends ContextTemplate_1_0 {
    public ContextTemplate_2_0() {
        super();
    }
}

class ArgumentTemplate_2_0 extends ArgumentTemplate_1_0 {
    public ArgumentTemplate_2_0() {
        super();

        // valid child elements
        validChildren       = new Class[1];
        validChildren[0]    = DescribeElement.class;

        childCardinality    = new byte[1];
        childCardinality[0] = ElementValidationTemplate.ZERO_OR_MORE;

        // attribute validation information
        validAttributes     = new String[8];
        validAttributes[0]  = "name";
        validAttributes[1]  = "intent";
        validAttributes[2]  = "intentdescribe";
        validAttributes[3]  = "type";
        validAttributes[4]  = "context";
        validAttributes[5]  = "detail";
        validAttributes[6]  = "formatter";
        validAttributes[7]  = "password";

        mandatory           = new boolean[8];
        mandatory[0]        = false;
        mandatory[1]        = false;
        mandatory[2]        = false;
        mandatory[3]        = false;
        mandatory[4]        = false;
        mandatory[5]        = false;
        mandatory[6]        = false;
        mandatory[7]        = false;
        
        defaultValues       = new String[8];
        defaultValues[1]    = "in";
        defaultValues[2]    = "none";
        defaultValues[4]    = "context";
        defaultValues[5]    = "expert";
        defaultValues[7]    = "no";
        
        attributeTypes      = null;
        
        enumAttrValues      = new String[8][10];
        enumAttrValues[1][0]= "in";
        enumAttrValues[1][1]= "out";
        enumAttrValues[1][2]= "inout";

        enumAttrValues[2][0]= "in";
        enumAttrValues[2][1]= "out";
        enumAttrValues[2][2]= "inout";
        enumAttrValues[2][3]= "none";
        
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
        enumAttrValues[5][0]= "expert";
        enumAttrValues[5][1]= "standard";
        
        enumAttrValues[7][0]= "yes";
        enumAttrValues[7][1]= "no";

        // value validation information
        mixedContent        = Boolean.FALSE; // alternatively this could be null, thus null is interpreted as false
        valueType           = null;
        defaultValue        = null;
        enumValValues       = null;
    }
}

class MessageTemplate_2_0 extends MessageTemplate_1_0 {
    public MessageTemplate_2_0() {
        super();
    }
}


class ProcedureTemplate_2_0 extends ProcedureTemplate_1_0 {

    public ProcedureTemplate_2_0() {
        super();
        
        int NUMBER_OF_ATTRIBUTES = 9;
        
        // valid child elements
        validChildren       = new Class[5];
        validChildren[0]    = DescribeElement.class;
        validChildren[1]    = MemberElement.class;
        validChildren[2]    = DeprecatedElement.class;
        validChildren[3]    = ArgumentElement.class;
        validChildren[4]    = InformationElement.class;

        childCardinality    = new byte[5];
        childCardinality[0] = ElementValidationTemplate.ZERO_OR_MORE;
        childCardinality[1] = ElementValidationTemplate.ZERO_OR_MORE;
        childCardinality[2] = ElementValidationTemplate.ONCE_OR_NOT;
        childCardinality[3] = ElementValidationTemplate.ZERO_OR_MORE;
        childCardinality[4] = ElementValidationTemplate.ONCE_OR_NOT;

        // attribute validation information
        validAttributes     = new String[ NUMBER_OF_ATTRIBUTES ];
        validAttributes[0]  = "name";
        validAttributes[1]  = "method";
        validAttributes[2]  = "public";
        validAttributes[3]  = "prefer";
        validAttributes[4]  = "detail";
        validAttributes[5]  = "foreground";
        validAttributes[6]  = "argLength";
        validAttributes[7]	= "selfdescribe";
        validAttributes[8]	= "category";
        
        mandatory           = new boolean[ NUMBER_OF_ATTRIBUTES ];
        mandatory[0]        = true;
        mandatory[1]        = true;
        mandatory[2]        = false;
        mandatory[3]        = false;
        mandatory[4]        = false;
        mandatory[5]        = false;
        mandatory[6]        = false;
        mandatory[7]		= false;
        mandatory[8]		= false;
        
        defaultValues       = new String[ NUMBER_OF_ATTRIBUTES ];
        defaultValues[2]    = "true";
        defaultValues[3]    = "rep";
        defaultValues[4]    = "expert";
        defaultValues[5]    = "false";
        defaultValues[6]    = "fixed";
        defaultValues[7]    = "false";
        defaultValues[8]    = "";

        attributeTypes      = null;
        
        enumAttrValues      = new String[NUMBER_OF_ATTRIBUTES][3];
        enumAttrValues[2][0]= "true";
        enumAttrValues[2][1]= "false";

        enumAttrValues[3][0]= "ini";
        enumAttrValues[3][1]= "rep";
        enumAttrValues[3][2]= "fin";
        
        enumAttrValues[4][0]= "expert";
        enumAttrValues[4][1]= "standard";
        
        enumAttrValues[5][0]= "true";
        enumAttrValues[5][1]= "false";

        enumAttrValues[6][0]= "variable";
        enumAttrValues[6][1]= "fixed";

        enumAttrValues[7][0]= "true";
        enumAttrValues[7][1]= "false";

        // value validation information
        mixedContent        = Boolean.FALSE; // alternatively this could be null, thus null is interpreted as false
        valueType           = null;
        defaultValue        = null;
        enumValValues       = null;
    }
}


class PrimitiveTemplate_2_0 extends ElementValidationTemplate {

    public PrimitiveTemplate_2_0() {
        super();
        
        // the described element/class
        describedClass = PrimitiveElement.class;

        // valid child elements
        validChildren       = new Class[5];
        validChildren[0]    = DescribeElement.class;
        validChildren[1]    = MinValueElement.class;
        validChildren[2]    = MaxValueElement.class;
        validChildren[3]    = EnumElement.class;
        validChildren[4]    = FixedElement.class;

        childCardinality    = new byte[5];
        childCardinality[0] = ElementValidationTemplate.ONCE_OR_NOT;
        childCardinality[1] = ElementValidationTemplate.ONCE_OR_NOT;
        childCardinality[2] = ElementValidationTemplate.ONCE_OR_NOT;
        childCardinality[3] = ElementValidationTemplate.ZERO_OR_MORE;
        childCardinality[4] = ElementValidationTemplate.ONCE_OR_NOT;

        // attribute validation information
        validAttributes     = new String[6];
        validAttributes[0]  = "alias";
        validAttributes[1]  = "base";
        validAttributes[2]  = "option";
        validAttributes[3]  = "rewriter";
        validAttributes[4]  = "password";
        validAttributes[5]	= "validator";
        
        
        mandatory           = new boolean[6];
        mandatory[0]        = true;
        mandatory[1]        = false;
        mandatory[2]        = false;
        mandatory[3]        = false;
        mandatory[4]        = false;
        mandatory[5]        = false;
        
        defaultValues       = new String[6];
        defaultValues[2]	= "none";
        defaultValues[4]	= "no";
        
        attributeTypes      = null;
        
        enumAttrValues      = new String[6][2];
        enumAttrValues[2][0]= "none";
        enumAttrValues[2][1]= "rewriter";
        enumAttrValues[4][0]= "no";
        enumAttrValues[4][1]= "yes";
    
        // value validation information
        mixedContent        = Boolean.FALSE; // alternatively this could be null, null is interpreted as false
        valueType           = null;
        defaultValue        = null;
        enumValValues       = null;
    }
}


class ComplexTemplate_2_0 extends ElementValidationTemplate {

    public ComplexTemplate_2_0() {
        super();
        
        // the described element/class
        describedClass = ComplexElement.class;

        // valid child elements
        validChildren       = new Class[2];
        validChildren[0]    = DescribeElement.class;
        validChildren[1]    = FieldElement.class;

        childCardinality    = new byte[2];
        childCardinality[0] = ElementValidationTemplate.ONCE_OR_NOT;
        childCardinality[1] = ElementValidationTemplate.ZERO_OR_MORE;

        // attribute validation information
        validAttributes     = new String[7];
        validAttributes[0]  = "alias";
        validAttributes[1]  = "name";
        validAttributes[2]  = "base";
        validAttributes[3]  = "option";
        validAttributes[4]  = "rewriter";
        validAttributes[5]  = "password";
        validAttributes[6]	= "validator";
        
        mandatory           = new boolean[7];
        mandatory[0]        = true;
        mandatory[1]        = false;
        mandatory[2]		= false;
        mandatory[3]		= false;
        mandatory[4]		= false;
        mandatory[5]		= false;
        mandatory[6]		= false;
        
        defaultValues       = new String[7];
        defaultValues[3]	= "none";
        defaultValues[5]	= "no";
        
        attributeTypes      = null;
        
        enumAttrValues      = new String[7][2];
        enumAttrValues[3][0]= "none";
        enumAttrValues[3][1]= "rewriter";
        enumAttrValues[5][0]= "no";
        enumAttrValues[5][1]= "yes";
    
        // value validation information
        mixedContent        = Boolean.FALSE; // alternatively this could be null, null is interpreted as false
        valueType           = null;
        defaultValue        = null;
        enumValValues       = null;
    }
}


class MinValueTemplate_2_0 extends ElementValidationTemplate {

    public MinValueTemplate_2_0() {
        super();
        
        // the described element/class
        describedClass = MinValueElement.class;

        // valid child elements
        validChildren       = new Class[1];
        validChildren[0]    = DescribeElement.class;

        childCardinality    = new byte[1];
        childCardinality[0] = ElementValidationTemplate.ONCE_OR_NOT;

        // attribute validation information
        validAttributes     = new String[1];
        validAttributes[0]  = "value";
        
        mandatory           = new boolean[1];
        mandatory[0]        = true;
        
        defaultValues       = null;
        
        attributeTypes      = null;
        
        enumAttrValues      = null;
    
        // value validation information
        mixedContent        = Boolean.FALSE; // alternatively this could be null, null is interpreted as false
        valueType           = null;
        defaultValue        = null;
        enumValValues       = null;
    }
}


class MaxValueTemplate_2_0 extends ElementValidationTemplate {

    public MaxValueTemplate_2_0() {
        super();
        
        // the described element/class
        describedClass = MaxValueElement.class;

        // valid child elements
        validChildren       = new Class[1];
        validChildren[0]    = DescribeElement.class;

        childCardinality    = new byte[1];
        childCardinality[0] = ElementValidationTemplate.ONCE_OR_NOT;

        // attribute validation information
        validAttributes     = new String[1];
        validAttributes[0]  = "value";
        
        mandatory           = new boolean[1];
        mandatory[0]        = true;
        
        defaultValues       = null;
        
        attributeTypes      = null;
        
        enumAttrValues      = null;
    
        // value validation information
        mixedContent        = Boolean.FALSE; // alternatively this could be null, null is interpreted as false
        valueType           = null;
        defaultValue        = null;
        enumValValues       = null;
    }
}


class EnumTemplate_2_0 extends ElementValidationTemplate {

    public EnumTemplate_2_0() {
        super();
        
        // the described element/class
        describedClass = EnumElement.class;

        // valid child elements
        validChildren       = new Class[1];
        validChildren[0]    = DescribeElement.class;

        childCardinality    = new byte[1];
        childCardinality[0] = ElementValidationTemplate.ONCE_OR_NOT;

        // attribute validation information
        validAttributes     = new String[1];
        validAttributes[0]  = "value";
        
        mandatory           = new boolean[1];
        mandatory[0]        = true;
        
        defaultValues       = null;
        
        attributeTypes      = null;
        
        enumAttrValues      = null;
    
        // value validation information
        mixedContent        = Boolean.FALSE; // alternatively this could be null, null is interpreted as false
        valueType           = null;
        defaultValue        = null;
        enumValValues       = null;
    }
}


class FixedTemplate_2_0 extends ElementValidationTemplate {

    public FixedTemplate_2_0() {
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
        mandatory[0]        = true;
        
        defaultValues       = null;
        
        attributeTypes      = null;
        
        enumAttrValues      = null;
    
        // value validation information
        mixedContent        = Boolean.FALSE; // alternatively this could be null, null is interpreted as false
        valueType           = null;
        defaultValue        = null;
        enumValValues       = null;
    }
}


class FieldTemplate_2_0 extends ElementValidationTemplate {

    public FieldTemplate_2_0() {
        super();
        
        // the described element/class
        describedClass = FieldElement.class;

        // valid child elements
        validChildren       = new Class[1];
        validChildren[0]    = DescribeElement.class;

        childCardinality    = new byte[1];
        childCardinality[0] = ElementValidationTemplate.ONCE_OR_NOT;

        // attribute validation information
        validAttributes     = new String[4];
        validAttributes[0]  = "name";
        validAttributes[1]  = "type";
        validAttributes[2]  = "write";
        validAttributes[3]  = "compulsory";

        mandatory           = new boolean[4];
        mandatory[0]        = true;
        mandatory[1]        = false;
        mandatory[2]        = false;
        mandatory[3]        = false;

        defaultValues       = new String[4];
        defaultValues[2]    = "false";
        defaultValues[3]    = "false";
        
        attributeTypes      = null;
        
        enumAttrValues      = new String[4][2];
        enumAttrValues[2][0]= "true";
        enumAttrValues[2][1]= "false";
        enumAttrValues[3][0]= "true";
        enumAttrValues[3][1]= "false";

        // value validation information
        mixedContent        = Boolean.FALSE; // alternatively this could be null, null is interpreted as false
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
