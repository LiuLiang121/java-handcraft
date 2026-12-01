//public class MyArrayList<E> {
//    private Object[] elements;
//    private int size;
//
//    public MyArrayList() {
//        elements = new Object[10];
//    }
//
//    public void add(E e) {
//        if (size == elements.length) {
//            grow();
//        }
//        elements[size++] = e;
//    }
//
//    @SuppressWarnings("unchecked")
//    public E get(int index) {
//        if (index < 0 || index >= size) {
//            throw new IndexOutOfBoundsException("index=" + index + ", size=" + size);
//        }
//        return (E) elements[index];
//    }
//
//    public int size() { return size; }
//
//    public int capacity() { return elements.length; }
//
//    private void grow() {
//        int oldCapacity = elements.length;
//        int newCapacity = oldCapacity + (oldCapacity >> 1);
//        Object[] newElements = new Object[newCapacity];
//        System.arraycopy(elements, 0, newElements, 0, oldCapacity);
//        elements = newElements;
//        System.out.println("扩容: " + oldCapacity + " -> " + newCapacity);
//    }
//}


public class MyArrayList<E>{
    private int size;
    private Object[] elements;

    public MyArrayList(){
        elements = new Object[10];
    }

    public void add(E e){
        if (size == elements.length){
            grow();

        }
        elements[size] = e;
        size++;
    }

    public E get(int index) {
        if (index < 0 || index >= size) {
            throw new IndexOutOfBoundsException("index=" + index + ", size=" + size);
        }
        return (E) elements[index];
    }
    public int size(){
        return size;
    }
    public int capacity(){
        return elements.length;
    }
    private void grow(){
        int oldCapacity = elements.length;
        int newCapacity = oldCapacity  + (oldCapacity >> 1);
        Object[] newElements = new Object[newCapacity];
        System.arraycopy(elements, 0, newElements, 0, oldCapacity);
        elements = newElements;
        System.out.println("扩容: " + oldCapacity + " -> " + newCapacity);
    }

}