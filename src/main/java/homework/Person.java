package homework;


import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class Person {
    private String name;
    private Integer age;

    public void 한살더하기(){
        this.age = this.age + 1;
    }

    public void 나이설정(Integer a){
        if(a > 0 && a < 100) {
            this.age = a;
        }
        else{
            System.out.println("error age");
        }
    }

    public static void main(String[] args){
        var a = new Person();
        a.setName("서지민"); // 기본값 설정
        a.setAge(0); // 기본값 설정
        a.나이설정(101);
        a.한살더하기();
        System.out.println(a.getAge());
    }




}
