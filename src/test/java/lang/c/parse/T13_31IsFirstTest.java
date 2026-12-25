package lang.c.parse;

import org.junit.Test;
import org.junit.experimental.runners.Enclosed;
import org.junit.runner.RunWith;

import lang.FatalErrorException;
import lang.c.testhelpter.IsFirstTestHelper;

@RunWith(Enclosed.class)
public class T13_31IsFirstTest {
    public static class TypeItemTest {
        IsFirstTestHelper<TypeItem> helper = new IsFirstTestHelper<>(TypeItem.class);

        @Test
        public void trueTest() throws FatalErrorException {
            String[] ok = {
                    "int",      
                    "int*",     
                    "int[]",    
                    "int*[]",   
            };
            helper.trueListTest(ok);
        }

        @Test
        public void falseTest() throws FatalErrorException {
            String[] ng = {
                    "void",     
                    "const",    
                    "func",     
                    "*",        
                    "[",        
                    "]",        
                    "(",        
                    ")",        
                    ";",        
                    ",",        
                    "a",        
                    "123",      
                    "",         
            };
            helper.falseListTest(ng);
        }
    }

    public static class TypeListTest {
        IsFirstTestHelper<TypeList> helper = new IsFirstTestHelper<>(TypeList.class);

        @Test
        public void trueTest() throws FatalErrorException {
            String[] ok = {
                    "int",          
                    "int, int",     
                    "int*",         
                    "int[]",        
            };
            helper.trueListTest(ok);
        }

        @Test
        public void falseTest() throws FatalErrorException {
            String[] ng = {
                    "void",     
                    "const",    
                    "func",     
                    "*",        
                    ",",        
                    "a",        
                    "123",      
                    "(",        
                    ")",        
                    "",         
            };
            helper.falseListTest(ng);
        }
    }

    public static class ArgItemTest {
        IsFirstTestHelper<ArgItem> helper = new IsFirstTestHelper<>(ArgItem.class);

        @Test
        public void trueTest() throws FatalErrorException {
            String[] ok = {
                    "int i_a",      
                    "int *ip_p",    
                    "int ia_arr[]", 
                    "int *ipa[]",   
            };
            helper.trueListTest(ok);
        }

        @Test
        public void falseTest() throws FatalErrorException {
            String[] ng = {
                    "void",     
                    "const",    
                    "func",     
                    "*ip_p",    
                    "i_a",      
                    ",",        
                    "(",        
                    ")",        
                    "123",      
                    "",         
            };
            helper.falseListTest(ng);
        }
    }

    public static class ArgListTest {
        IsFirstTestHelper<ArgList> helper = new IsFirstTestHelper<>(ArgList.class);

        @Test
        public void trueTest() throws FatalErrorException {
            String[] ok = {
                    "int i_a",              
                    "int i_a, int i_b",     
                    "int *ip_p",            
                    "int ia_arr[]",         
            };
            helper.trueListTest(ok);
        }

        @Test
        public void falseTest() throws FatalErrorException {
            String[] ng = {
                    "void",     
                    "const",    
                    "func",     
                    "*ip_p",    
                    "i_a",      
                    ",",        
                    "(",        
                    ")",        
                    "123",      
                    "",         
            };
            helper.falseListTest(ng);
        }
    }
}
