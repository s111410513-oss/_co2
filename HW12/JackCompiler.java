import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

/** Nand2Tetris Project 11 Jack-to-VM compiler. Java 11+. */
public class JackCompiler {
    static final Set<String> KEYWORDS = new HashSet<>(Arrays.asList(
        "class","constructor","function","method","field","static","var",
        "int","char","boolean","void","true","false","null","this",
        "let","do","if","else","while","return"
    ));
    static final Set<String> SYMBOLS = new HashSet<>(Arrays.asList(
        "{","}","(",")","[","]",".",",",";","+","-","*","/","&","|","<",">","=","~"
    ));

    static class Token {
        String value, type;
        Token(String v, String t) { value=v; type=t; }
    }

    static class Tokenizer {
        final String source;
        final List<Token> tokens = new ArrayList<>();
        int p=0;
        Tokenizer(String s) { source=s; scan(); }
        void scan() {
            while (p < source.length()) {
                char c=source.charAt(p);
                if (Character.isWhitespace(c)) { p++; continue; }
                if (c=='/' && p+1<source.length() && source.charAt(p+1)=='/') {
                    p+=2; while(p<source.length() && source.charAt(p)!='\n') p++; continue;
                }
                if (c=='/' && p+1<source.length() && source.charAt(p+1)=='*') {
                    p+=2; while(p+1<source.length() && !(source.charAt(p)=='*' && source.charAt(p+1)=='/')) p++;
                    p=Math.min(source.length(),p+2); continue;
                }
                if (c=='"') {
                    p++; StringBuilder b=new StringBuilder();
                    while(p<source.length() && source.charAt(p)!='"') {
                        if(source.charAt(p)=='\n' || source.charAt(p)=='\r') throw error("字串不可跨行");
                        b.append(source.charAt(p++));
                    }
                    if(p>=source.length()) throw error("字串缺少結尾雙引號");
                    p++; tokens.add(new Token(b.toString(),"stringConstant")); continue;
                }
                if (SYMBOLS.contains(String.valueOf(c))) { tokens.add(new Token(String.valueOf(c),"symbol")); p++; continue; }
                if (Character.isDigit(c)) {
                    int start=p; while(p<source.length() && Character.isDigit(source.charAt(p))) p++;
                    String n=source.substring(start,p); int v=Integer.parseInt(n);
                    if(v>32767) throw error("整數常數超出 0~32767："+n);
                    tokens.add(new Token(n,"integerConstant")); continue;
                }
                if (Character.isLetter(c) || c=='_') {
                    int start=p; while(p<source.length() && (Character.isLetterOrDigit(source.charAt(p)) || source.charAt(p)=='_')) p++;
                    String w=source.substring(start,p);
                    tokens.add(new Token(w,KEYWORDS.contains(w)?"keyword":"identifier")); continue;
                }
                throw error("無法辨識的字元："+c);
            }
        }
        IllegalArgumentException error(String m) { return new IllegalArgumentException(m+"（字元位置 "+p+"）"); }
    }

    static class Symbol { String type, kind; int index; Symbol(String t,String k,int i){type=t;kind=k;index=i;} }
    static class SymbolTable {
        Map<String,Symbol> classScope=new LinkedHashMap<>(), subScope=new LinkedHashMap<>();
        int statics, fields, args, locals;
        void startSubroutine(){ subScope.clear(); args=0; locals=0; }
        void define(String name,String type,String kind){
            int i;
            switch(kind){case "static":i=statics++;break;case "field":i=fields++;break;case "argument":i=args++;break;default:i=locals++;kind="var";}
            Map<String,Symbol> m=(kind.equals("static")||kind.equals("field"))?classScope:subScope;
            if(m.containsKey(name)) throw new IllegalArgumentException("重複宣告變數："+name);
            m.put(name,new Symbol(type,kind,i));
        }
        Symbol get(String n){ Symbol s=subScope.get(n); return s!=null?s:classScope.get(n); }
        int count(String kind){switch(kind){case "static":return statics;case "field":return fields;case "argument":return args;default:return locals;}}
    }

    static class VMWriter {
        StringBuilder out=new StringBuilder();
        void write(String s){out.append(s).append('\n');}
        void push(String seg,int i){write("push "+seg+" "+i);} void pop(String seg,int i){write("pop "+seg+" "+i);}
        void arithmetic(String op){write(op);} void label(String s){write("label "+s);} void goTo(String s){write("goto "+s);}
        void ifGoTo(String s){write("if-goto "+s);} void call(String n,int a){write("call "+n+" "+a);}
        void function(String n,int l){write("function "+n+" "+l);} void ret(){write("return");}
    }

    static class CompilationEngine {
        final List<Token> ts; int pos=0; final VMWriter vm=new VMWriter(); final SymbolTable st=new SymbolTable();
        String className=""; int labelIndex=0; String subroutineKind="";
        CompilationEngine(List<Token> t){ts=t;}
        Token peek(){return pos<ts.size()?ts.get(pos):new Token("<EOF>","eof");}
        String val(){return peek().value;}
        boolean accept(String s){if(val().equals(s)){pos++;return true;}return false;}
        Token take(){if(pos>=ts.size()) fail("意外的檔案結尾");return ts.get(pos++);}
        String expect(String s){if(!accept(s))fail("預期 '"+s+"'，但讀到 '"+val()+"'");return s;}
        String identifier(){Token t=take();if(!t.type.equals("identifier"))fail("預期識別字，讀到 '"+t.value+"'");return t.value;}
        void fail(String m){throw new IllegalArgumentException("Token "+pos+"："+m);}
        String type(){if(val().equals("int")||val().equals("char")||val().equals("boolean"))return take().value;return identifier();}
        String kindOf(String name){Symbol s=st.get(name);if(s==null)fail("未宣告的變數："+name);if(s.kind.equals("var"))return "local";if(s.kind.equals("field"))return "this";return s.kind;}
        int indexOf(String name){Symbol s=st.get(name);if(s==null)fail("未宣告的變數："+name);return s.index;}
        String newLabel(){return "L"+(labelIndex++);}
        void compileClass(){
            expect("class");className=identifier();expect("{");
            while(val().equals("static")||val().equals("field")) classVarDec();
            while(val().equals("constructor")||val().equals("function")||val().equals("method")) subroutine();
            expect("}");if(pos!=ts.size())fail("類別結束後仍有多餘內容");
        }
        void classVarDec(){String k=take().value;String t=type();String n=identifier();st.define(n,t,k);while(accept(","))st.define(identifier(),t,k);expect(";");}
        void subroutine(){
            subroutineKind=take().value;
            if(val().equals("void"))take();else type();
            String name=identifier();st.startSubroutine();
            if(subroutineKind.equals("method"))st.define("this",className,"argument");
            expect("(");parameterList();expect(")");expect("{");
            while(accept("var")){String t=type();st.define(identifier(),t,"var");while(accept(","))st.define(identifier(),t,"var");expect(";");}
            vm.function(className+"."+name,st.count("var"));
            if(subroutineKind.equals("constructor")){vm.push("constant",st.count("field"));vm.call("Memory.alloc",1);vm.pop("pointer",0);}
            else if(subroutineKind.equals("method")){vm.push("argument",0);vm.pop("pointer",0);}
            statements();expect("}");
        }
        void parameterList(){if(val().equals(")"))return;String t=type();st.define(identifier(),t,"argument");while(accept(",")){t=type();st.define(identifier(),t,"argument");}}
        void statements(){while(true){switch(val()){case "let":letStatement();break;case "if":ifStatement();break;case "while":whileStatement();break;case "do":doStatement();break;case "return":returnStatement();break;default:return;}}}
        void letStatement(){expect("let");String n=identifier();boolean array=accept("[");if(array){pushVar(n);expression();expect("]");vm.arithmetic("add");}expect("=");expression();expect(";");if(array){vm.pop("temp",0);vm.pop("pointer",1);vm.push("temp",0);vm.pop("that",0);}else popVar(n);}
        void ifStatement(){expect("if");String otherwise=newLabel(),end=newLabel();expect("(");expression();expect(")");vm.arithmetic("not");vm.ifGoTo(otherwise);expect("{");statements();expect("}");if(accept("else")){vm.goTo(end);vm.label(otherwise);expect("{");statements();expect("}");vm.label(end);}else vm.label(otherwise);}
        void whileStatement(){expect("while");String start=newLabel(),end=newLabel();vm.label(start);expect("(");expression();expect(")");vm.arithmetic("not");vm.ifGoTo(end);expect("{");statements();expect("}");vm.goTo(start);vm.label(end);}
        void doStatement(){expect("do");compileCall();expect(";");vm.pop("temp",0);}
        void returnStatement(){expect("return");if(!val().equals(";"))expression();else vm.push("constant",0);expect(";");vm.ret();}
        void expression(){term();while(isOp(val())){String op=take().value;term();writeOp(op);}}
        boolean isOp(String s){return Arrays.asList("+","-","*","/","&","|","<",">","=").contains(s);}
        void term(){Token t=peek();
            if(t.type.equals("integerConstant")){take();vm.push("constant",Integer.parseInt(t.value));return;}
            if(t.type.equals("stringConstant")){take();vm.push("constant",t.value.length());vm.call("String.new",1);for(int i=0;i<t.value.length();i++){vm.push("constant",t.value.charAt(i));vm.call("String.appendChar",2);}return;}
            if(t.type.equals("keyword")){take();switch(t.value){case "true":vm.push("constant",0);vm.arithmetic("not");break;case "false":case "null":vm.push("constant",0);break;case "this":vm.push("pointer",0);break;default:fail("不合法的關鍵字常數："+t.value);}return;}
            if(accept("(")){expression();expect(")");return;}
            if(val().equals("-")||val().equals("~")){String op=take().value;term();vm.arithmetic(op.equals("-")?"neg":"not");return;}
            if(t.type.equals("identifier")){
                String n=take().value;
                if(accept("[")){pushVar(n);expression();expect("]");vm.arithmetic("add");vm.pop("pointer",1);vm.push("that",0);return;}
                if(val().equals("(")||val().equals(".")){compileCallAfterName(n);return;}
                pushVar(n);return;
            }
            fail("不合法的運算式項目："+val());
        }
        void compileCall(){String n=identifier();compileCallAfterName(n);}
        void compileCallAfterName(String n){String target;int count=0;
            if(accept(".")){String member=identifier();Symbol s=st.get(n);if(s!=null){pushVar(n);count=1;target=s.type+"."+member;}else target=n+"."+member;}
            else {vm.push("pointer",0);count=1;target=className+"."+n;}
            expect("(");count+=expressionList();expect(")");vm.call(target,count);
        }
        int expressionList(){int n=0;if(val().equals(")"))return 0;expression();n++;while(accept(",")){expression();n++;}return n;}
        void pushVar(String n){String k=kindOf(n);vm.push(k,indexOf(n));}
        void popVar(String n){String k=kindOf(n);vm.pop(k,indexOf(n));}
        void writeOp(String op){switch(op){case "+":vm.arithmetic("add");break;case "-":vm.arithmetic("sub");break;case "&":vm.arithmetic("and");break;case "|":vm.arithmetic("or");break;case "<":vm.arithmetic("lt");break;case ">":vm.arithmetic("gt");break;case "=":vm.arithmetic("eq");break;case "*":vm.call("Math.multiply",2);break;case "/":vm.call("Math.divide",2);break;}}
    }

    static void compileFile(Path file) throws IOException {
        String source=Files.readString(file,StandardCharsets.UTF_8);
        Tokenizer tokenizer=new Tokenizer(source);
        CompilationEngine engine=new CompilationEngine(tokenizer.tokens);
        engine.compileClass();
        Path output=file.resolveSibling(stripExtension(file.getFileName().toString())+".vm");
        Files.writeString(output,engine.vm.out.toString(),StandardCharsets.UTF_8);
        System.out.println("完成："+file+" -> "+output);
    }
    static String stripExtension(String s){int i=s.lastIndexOf('.');return i<0?s:s.substring(0,i);}
    public static void main(String[] args) {
        if(args.length!=1){System.out.println("用法：java JackCompiler <.jack檔案或資料夾>");return;}
        Path path=Paths.get(args[0]);
        try {
            if(Files.isDirectory(path)){
                List<Path> files=new ArrayList<>();try(DirectoryStream<Path> ds=Files.newDirectoryStream(path,"*.jack")){for(Path p:ds)files.add(p);}
                files.sort(Comparator.comparing(p->p.getFileName().toString()));
                if(files.isEmpty()){System.out.println("資料夾內找不到 .jack 檔案");return;}
                for(Path f:files)compileFile(f);
            } else if(Files.isRegularFile(path)&&path.toString().endsWith(".jack")) compileFile(path);
            else System.out.println("請輸入有效的 .jack 檔案或資料夾路徑");
        } catch(Exception e){System.err.println("編譯失敗："+e.getMessage());System.exit(1);}
    }
}