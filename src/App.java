import java.util.Scanner;

public class App {
    public static void main(String[] args) throws Exception {
        Scanner scanner = new Scanner(System.in);
        while (true) {
            System.out.println("Write an equation or write exit to quit");
            String input = scanner.nextLine();
            if(input.equals("exit")){
                break;
            } 
            char[] chararr = input.toCharArray();
            intref i = new intref();
            i.val = 0;
            node start = parseString(chararr, 0, false, i);
            // system.out.println(start.val);
            int answer = getVal(start);
            System.out.println(answer);
        }
        scanner.close();
    }

    static node doOperation(operation op) {
        //System.out.println(op.left.val+ " " + op.function + " " + op.right.val);
        switch (op.function) {
            case '*':
                op.left.val = op.left.val * op.right.val;
                break;
            case '+':
                op.left.val = op.left.val + op.right.val;
                break;
            case '/':
                op.left.val = op.left.val/op.right.val;
                break;
            case '-':
                op.left.val = op.left.val - op.right.val;
                break;
            default:
                break;
        }
        //System.out.println(op.left.val);
        op.left.right = op.right.right;
        if (op.right.right != null) {
            op.right.right.left = op.left;
        }
        op.right = null;
        // om det går ta bort op och op.right
        return op.left;
    }

    static operation createOperation(char optype, int priority, node lastNode, operation lastOperation) {
        if (lastOperation != null) {
            // error
        }
        if (lastNode == null) {
            // error
        }
        lastOperation = new operation();
        lastOperation.left = lastNode;
        lastNode.right = lastOperation;
        lastOperation.priority = priority;
        lastOperation.function = optype;
        return lastOperation;
    }

    static node parseString(char[] chararr, int startat, boolean isinpar, intref i) {
        i.val--;
        node lastnode = null;
        operation lastOperation = null;
        node firstnode = null;
        while (i.val < chararr.length - 1) {
            if (lastnode != null && firstnode == null) {
                firstnode = lastnode;
            }
            i.val++;
            if (chararr[i.val] == ' ')
                continue;
            if (Character.isDigit(chararr[i.val])) {
                if (lastOperation == null && lastnode != null && lastnode.recnode == null) {
                    lastnode.val = lastnode.val * 10 + Character.getNumericValue(chararr[i.val]);
                    // system.out.println("opsies");
                    continue;
                }
                node cur = new node();
                cur.val = Character.getNumericValue(chararr[i.val]);
                if (lastOperation != null) {
                    lastOperation.right = cur;
                    cur.left = lastOperation;
                }
                lastnode = cur;
                lastOperation = null;
                continue;
            }
            switch (chararr[i.val]) {
                case '(':
                    i.val += 1;
                    node retnode = parseString(chararr, startat, isinpar, i);
                    if(lastnode != null){
                        //error
                    }
                    lastnode = new node();
                    lastnode.recnode = retnode;
                    if(lastOperation != null){
                        lastOperation.right = lastnode;
                        lastnode.left = lastOperation;
                    }
                    break;
                case ')':
                    if (isinpar == false) {
                        // do some error
                    }
                    return firstnode;
                case '*':
                    lastOperation = createOperation('*', 3, lastnode, lastOperation);
                    lastnode = null;
                    break;
                case '/':
                    lastOperation = createOperation('/', 3, lastnode, lastOperation);
                    lastnode = null;
                    break;
                case '+':
                    lastOperation = createOperation('+', 1, lastnode, lastOperation);
                    lastnode = null;
                    break;
                case '-':
                    lastOperation = createOperation('-', 1, lastnode, lastOperation);
                    lastnode = null;
                    break;
            }
        }
        return firstnode;
    }

    static int getVal(node nod) {
        // system.out.println("in getval");
        // system.out.println((nod.left == null));
        // system.out.println(nod.right == null);
        while (nod.left != null || nod.right != null || nod.recnode != null) {
            // system.out.println(nod.val);
            if (nod.recnode != null) {
                nod.val = getVal(nod.recnode);
                nod.recnode = null;
                continue;
            }
            if (nod.left == null && nod.right == null) {
                break;
            }
            if (nod.right == null) {
                // system.out.println(nod.left == null);
                nod = doOperation(nod.left);
                continue;
            }
            if (nod.left == null) {
                nod = nod.right.right;
                continue;
            }
            if (nod.left.priority >= nod.right.priority) {
                nod = doOperation(nod.left);
            } else {
                nod = nod.right.right;
            }
        }
        return nod.val;
    }
}

class operation {
    node left;
    node right;
    int priority;
    char function;
}

class node {
    int val;
    operation left;
    operation right;
    node recnode;
}

class intref {
    int val;
}
