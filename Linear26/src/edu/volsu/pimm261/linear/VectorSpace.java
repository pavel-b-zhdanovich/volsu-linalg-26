package src.edu.volsu.pimm261.linear;

import java.util.ArrayList;
import java.util.function.Function;
import java.util.function.IntFunction;
import java.util.stream.IntStream;
import java.util.stream.Stream;

public class VectorSpace<T extends IField<T>> implements Cloneable{
	protected ArrayList<T> components;
	private Integer dimension=1;

	public T getAt(Integer i) {
		return this.components.get(i);
	}
	
	interface ImyAction<T>{
		public T getValue(Integer i);
	}
	
	//TASK Татаров Никита
	public VectorSpace<T> buildVectorOld (ImyAction<T> action){
		ArrayList<T> arr = IntStream.range(0, dimension)
		.mapToObj(action::getValue)
		.collect(java.util.stream.Collectors.toCollection(ArrayList::new));
		return new VectorSpace<T>(arr);	
	}
	//TASK (Бакланов Иван)
    public VectorSpace<T> buildVectorClassic(IntFunction<T> action) {
    ArrayList<T> arr = IntStream.range(0, dimension)
            .mapToObj(action::apply)
            .collect(java.util.stream.Collectors.toCollection(ArrayList::new));
    return new VectorSpace<T>(arr);
    }
	//TASK Бакланов Иван
	public VectorSpace<T> buildVectorClassic ( IntFunction<T> action){
		ArrayList<T> arr = new ArrayList<T>(dimension);
		for (int i = 0; i < dimension; i++) 
			arr.add( action.apply(i) );
		return new VectorSpace<T>(arr);	
	}
	
	public VectorSpace<T> buildVector ( IntFunction<T> action){
		ArrayList<T> arr = new ArrayList<T>();
		IntStream.range(0, dimension).forEach(i -> arr.add(action.apply(i)));
		return new VectorSpace<T>(arr);
	}
	
	//TASK (НЕ ДЕЛАТЬ)
	public VectorSpace<T> add1 (VectorSpace<T> that){
		ArrayList<T> arr = new ArrayList<T>(dimension);
		for (int i = 0; i < dimension; i++) 
			arr.add(this.getAt(i).add(that.getAt(i)));
		return new VectorSpace<T>(arr);	
	}
	
	public VectorSpace<T> add2 (VectorSpace<T> that){
		class MyAction implements ImyAction<T>{
			@Override
			public T getValue(Integer i) {
				return getAt(i).add(that.getAt(i));
			}
		}
		return buildVectorOld( new MyAction());
	}
	
	public VectorSpace<T> add3(VectorSpace<T> that){
		ImyAction<T> myAction = new ImyAction<T>(){
			public T getValue(Integer i) {
				return getAt(i).add(that.getAt(i));
			}
		};
		return buildVectorOld(myAction);
	}
	
	public VectorSpace<T> add4(VectorSpace<T> that){
		ImyAction<T> myAction = i -> getAt(i).add(that.getAt(i));
		return buildVectorOld(myAction);
	}
	
	public VectorSpace<T> add(VectorSpace<T> that){
		return buildVector(i -> getAt(i).add(that.getAt(i)));
	}
	
	//TASK Штиглец Андрей
	public VectorSpace<T> getOpposite1() {
	// ArrayList<T> arr = new ArrayList<T>(dimension);
	//	for (int i = 0; i < dimension; i++) 
	//		arr.add(this.getAt(i).getOpposite());
	ArrayList<T> arr = IntStream.range(0, dimension)
            .mapToObj(i -> this.getAt(i).getOpposite())
            .collect(Collectors.toCollection(ArrayList::new));
		
		return new VectorSpace<T>(arr);
	}
	
	public VectorSpace<T> getOpposite() {
		return buildVector(i -> this.getAt(i).getOpposite());
	}
	
	//TASK Айк Памбухчян
	public VectorSpace<T> diff1(VectorSpace<T> that) {
		ArrayList<T> arr = IntStream.range(0, dimesion)
			.mapToObj(i -> this.getAt(i).diff(that.getAt(i)))
			.collect(Collectors.toCollection(ArrayList::new));
		return new VectorSpace<T>(arr);
	}
	
	public VectorSpace<T> diff(VectorSpace<T> that) {
		return buildVector(i ->this.getAt(i).diff(that.getAt(i)));
	}
	
	public VectorSpace<T> multBy(T quotient) {
		return buildVector(i -> this.getAt(i).mult(quotient));
	}
	
	public Integer getDimension() {
		return this.dimension;
	}
	
	
	protected VectorSpace (ArrayList<T> arr) {						
		this.components = arr;
		this.dimension = arr.size();
}

	//TASK Иович Александр 
	//TASK Иович Александр
	public VectorSpace(String str, Function<String,T> parser ) {
    String[] parts = str.split(";");
    this.dimension = parts.length;

    components = new ArrayList<T>(this.dimension);
    IntStream.range(0, this.dimension)
            .forEach(i -> this.components.add(parser.apply(parts[i])));
}
	
	//TASK Андрей Кравченко
	public String toString() {
		String st="";
		int d = dimension-1;
		for (int i = 0; i < d; i++) {
			st=st+this.components.get(i)+", ";
		}
		return st+this.components.get(d);
	}
	
	//TASK
	public static <T extends IField<T> & Comparable<T>> T scalarProduct(VectorSpace<T> v1, VectorSpace<T> v2){
	
		int v1Dimm = v1.getDimension(); 
		int v2Dimm = v2.getDimension();
		if (v1Dimm != v2Dimm) {
			System.err.println("W -- Vectors of different dimensions!");
			new RuntimeException().printStackTrace();
		}
		T result = v1.getAt(0).getZero();
		int m = ((v1Dimm < v2Dimm)? v1Dimm : v2Dimm);
		for(int i = 0 ; i < m ; i++) {
			result = result.add(v1.getAt(i).mult(v2.getAt(i)));
		}
		return result;
	}

	/**
 * Проверяет, является ли вектор нулевым (все координаты равны нулю) Памбухчян */
public boolean isZero() {
	for (int i = 0; i < dimension; i++) {
		if (!this.getAt(i).isZero()) {
			return false;
		}
	}
	return true;
}

//DONE
public static <T extends IField<T> & Comparable<T>> boolean isNonNegative(VectorSpace<T> v) {
	for (int i = 0; i < v.getDimension(); i++) {
		T z = v.getAt(0).getZero();
		if (v.getAt(i).compareTo(z) < 0) return false;
	}
	return true;
}

public static <T extends IField<T> & Comparable<T>> boolean isNonNegativeS(VectorSpace<T> v) {
	T z = v.getAt(0).getZero();
	return v.components.stream().allMatch(c -> c.compareTo(z) >= 0);
}

//TODO клонирование

public VectorSpace<T> clone() {
	return new VectorSpace<T>(components);
	
}
	
	//TASK Горох А.
	//TODO Найти первую ненулевую координату вектора, начиная с номера i
	//Горох Алексей
	public Integer firstNotZeroCoordSinceNumberI(int i){
		if (i < 0) i = 0;                      // координаты нумеруются с 0
		for (int k = i; k < dimension; k++) {  // k — индекс с 0
			if (this.getAt(k).isZero())
				return k;                  // вернуть номер с 0
		}
		return -1;
	}

		//TODO Проверка двух векторов на равенство - сделан
		//TODO Получить из данного вектора новый вектор с переставленными i-й и j-й координатами - Иванов
	public VectorSpace<T> swap(int i, int j){
		ArrayList<T> newVector = new ArrayList<T>(this.components);
		newVector.set(i, this.getAt(j));
		newVector.set(j, this.getAt(i));
		return new VectorSpace<T>(newVector);
	}
	
		//TODO Проверить, все ли координаты вектора неотрицательны - сделан
		//TODO Проверить, является ли вектор i-м базисным вектором (0<= i < dimension)
		//TODO Создать вектор-константу (все координаты одинаковы) - Бощенко
	
	//DONE
	//TODO Создать вектор-константу (все координаты одинаковы) | Бощенко Д.А. 2026-11-25
		public static <T extends IField<T>> VectorSpace<T> getConstantVector(int dim, T value) {
			ArrayList<T> arr = new ArrayList<>(dim);
			IntStream.range(0, dim).forEach(i -> arr.add(value));
			return new VectorSpace<T>(arr);
		}
		
		//TODO Прибавить к i-й координате j-ю координату, умноженную на элемент  поля (Суровкин Никита)
		public VectorSpace<T> addCoordinate(int i, int j, T coefficient) {
			ArrayList<T> arr = new ArrayList<T>(components);
			arr.set(i, getAt(i).add(getAt(j).mult(coefficient)));
			return new VectorSpace<T>(arr);
		}

		//TODO Дан массив A векторов одной фиксированной размерности и массив C элементов поля. 
			//Размерности A и С совпадают. Найти линейную комбинацию векторов из A со скалярами из C.
		
		//TASK
		//Создать i-й базисный вектор (у которого на i-м месте стоит 1, а на остальных - нули)Памбухчян
		public static <T extends IField<T>> VectorSpace<T> basis(int n, int i, T unit){
			if (n <= 0 || i < 0 || i >= n){
				throw new IllegalArgumentException("Нужно 0 <= i < n");
			}
			VectorSpace<T> z = getConstantVector(n,unit.getZero());
			z.components.set(i, unit);
			return z;
		}		
		
		public static <T extends IField<T>> VectorSpace<T> basisAP(int n, int i, T unit){
			if (n <= 0 || i < 0 || i >= n){
				throw new IllegalArgumentException("Нужно 0 <= i < n");
			}
			ArrayList<T> arr =new ArrayList<T>(n);
			for (int k = 0; k < n; k++){
				arr.add((k==i) ? unit.getUnit() : unit.getZero());
			}
			return new VectorSpace<T>(arr);
		}
		
		public static void printStream() {
			IntStream.range(0, 10).filter(i -> (i%2==0)).forEach(i -> System.out.println(i));
		}
		
		public static <T extends IField<T>> VectorSpace<T> createVectorConstant(int dimension, T value) {
	        return new VectorSpace<T>(
	            Stream.generate(() -> value)
	            .limit(dimension)
	            .collect(java.util.stream.Collectors.toCollection(ArrayList::new ))
	        );
	    }
		
} 		
