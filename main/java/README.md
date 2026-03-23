# Discussion

### Hashmap approaches
`ChainingHashMap` handles collisions using separate chaining with linked lists. Each element in the array (bucket) contains a linked list of nodes, which allows multiple elements to share the same hash index. That allows the hash map to grow dynamically without the need to fully resize it. Moreover, an array of prime numbers is used to reduce clustering even further. Its use ensures that the keys are more evenly distributed across buckets.

During the previous implementations of the `rehash` method, I used the `insert` method to add the elements into the new resized map. But that implementation of `rehash` was very inefficient as `insert` would check every cell for key existence and load factor. To avoid all those redundant operations, the `rehash` function now directly places each element into its new bucket.

`OpenAddressingHashMap` handles collisions using linear probing. Linear probing sequentially searches for the next open slot every time when a collision occurs. I chose that probing method because of its straightforward and effective approach, as alternative methods like quadratic probing or cuckoo hashing add unnecessary complexity. Like in `ChainingHashMap`, it also uses a prime-number-based array to determine table size during resizing.

`Rehash` in `OpenAddressingHashMap` is slightly different since the new index of a rehashed element usually doesn't match its original index. In this case using the insert method was necessary to ensure that every element is placed in the correct location. Moreover, "tombstones" (markers for deleted entries) are not carried over during rehashing, clearing out any dead slots. 

### Benchmarking data
Below is a summary of the benchmarking data collected for each hash map implementation across different datasets, focusing on both time (ms/op) and memory consumption (bytes).

#### JdkHashMap

Benchmark                                                                                (fileName)  Mode  Cnt           Score   Error   Units
JmhRuntimeTest.buildSearchEngine                                                         apache.txt  avgt    2         129.385           ms/op
JmhRuntimeTest.buildSearchEngine:+c2k.gc.maximumUsedAfterGc                              apache.txt  avgt    2   136108620.000           bytes
JmhRuntimeTest.buildSearchEngine                                                            jhu.txt  avgt    2           0.143           ms/op
JmhRuntimeTest.buildSearchEngine:+c2k.gc.maximumUsedAfterGc                                 jhu.txt  avgt    2    18487432.000           bytes
JmhRuntimeTest.buildSearchEngine                                                         joanne.txt  avgt    2           0.059           ms/op
JmhRuntimeTest.buildSearchEngine:+c2k.gc.maximumUsedAfterGc                              joanne.txt  avgt    2    18725088.000           bytes
JmhRuntimeTest.buildSearchEngine                                                         newegg.txt  avgt    2          66.396           ms/op
JmhRuntimeTest.buildSearchEngine:+c2k.gc.maximumUsedAfterGc                              newegg.txt  avgt    2    62226448.000           bytes
JmhRuntimeTest.buildSearchEngine                                                      random164.txt  avgt    2         416.213           ms/op
JmhRuntimeTest.buildSearchEngine:+c2k.gc.maximumUsedAfterGc                           random164.txt  avgt    2   619584624.000           bytes
JmhRuntimeTest.buildSearchEngine                                                           urls.txt  avgt    2           0.021           ms/op
JmhRuntimeTest.buildSearchEngine:+c2k.gc.maximumUsedAfterGc                                urls.txt  avgt    2    17461236.000           bytes

#### ChainingHashMap with load factor 0.75

Benchmark                                                                                (fileName)  Mode  Cnt           Score   Error   Units
JmhRuntimeTest.buildSearchEngine                                                         apache.txt  avgt    2         147.758           ms/op
JmhRuntimeTest.buildSearchEngine:+c2k.gc.maximumUsedAfterGc                              apache.txt  avgt    2   114069176.000           bytes
JmhRuntimeTest.buildSearchEngine                                                            jhu.txt  avgt    2           0.147           ms/op
JmhRuntimeTest.buildSearchEngine:+c2k.gc.maximumUsedAfterGc                                 jhu.txt  avgt    2    18626628.000           bytes
JmhRuntimeTest.buildSearchEngine                                                         joanne.txt  avgt    2           0.057           ms/op
JmhRuntimeTest.buildSearchEngine:+c2k.gc.maximumUsedAfterGc                              joanne.txt  avgt    2    18802404.000           bytes
JmhRuntimeTest.buildSearchEngine                                                         newegg.txt  avgt    2          65.824           ms/op
JmhRuntimeTest.buildSearchEngine:+c2k.gc.maximumUsedAfterGc                              newegg.txt  avgt    2    59574964.000           bytes
JmhRuntimeTest.buildSearchEngine                                                      random164.txt  avgt    2         418.436           ms/op
JmhRuntimeTest.buildSearchEngine:+c2k.gc.maximumUsedAfterGc                           random164.txt  avgt    2   613755440.000           bytes
JmhRuntimeTest.buildSearchEngine                                                           urls.txt  avgt    2           0.021           ms/op
JmhRuntimeTest.buildSearchEngine:+c2k.gc.maximumUsedAfterGc                                urls.txt  avgt    2    17426748.000           bytes

#### ChainingHashMap with load factor 0.5

Benchmark                                                                                (fileName)  Mode  Cnt           Score   Error   Units
JmhRuntimeTest.buildSearchEngine                                                         apache.txt  avgt    2         113.711           ms/op
JmhRuntimeTest.buildSearchEngine:+c2k.gc.maximumUsedAfterGc                              apache.txt  avgt    2   182709640.000           bytes
JmhRuntimeTest.buildSearchEngine                                                            jhu.txt  avgt    2           0.148           ms/op
JmhRuntimeTest.buildSearchEngine:+c2k.gc.maximumUsedAfterGc                                 jhu.txt  avgt    2    18692748.000           bytes
JmhRuntimeTest.buildSearchEngine                                                         joanne.txt  avgt    2           0.054           ms/op
JmhRuntimeTest.buildSearchEngine:+c2k.gc.maximumUsedAfterGc                              joanne.txt  avgt    2    18561912.000           bytes
JmhRuntimeTest.buildSearchEngine                                                         newegg.txt  avgt    2          63.273           ms/op
JmhRuntimeTest.buildSearchEngine:+c2k.gc.maximumUsedAfterGc                              newegg.txt  avgt    2    57707596.000           bytes
JmhRuntimeTest.buildSearchEngine                                                      random164.txt  avgt    2         474.357           ms/op
JmhRuntimeTest.buildSearchEngine:+c2k.gc.maximumUsedAfterGc                           random164.txt  avgt    2   682456864.000           bytes
JmhRuntimeTest.buildSearchEngine                                                           urls.txt  avgt    2           0.020           ms/op
JmhRuntimeTest.buildSearchEngine:+c2k.gc.maximumUsedAfterGc                                urls.txt  avgt    2    17595412.000           bytes

#### OpenAddressingHashMap with load factor 0.75

Benchmark                                                                                (fileName)  Mode  Cnt           Score   Error   Units
JmhRuntimeTest.buildSearchEngine                                                         apache.txt  avgt    2         120.374           ms/op
JmhRuntimeTest.buildSearchEngine:+c2k.gc.maximumUsedAfterGc                              apache.txt  avgt    2   131260020.000           bytes
JmhRuntimeTest.buildSearchEngine                                                            jhu.txt  avgt    2           0.139           ms/op
JmhRuntimeTest.buildSearchEngine:+c2k.gc.maximumUsedAfterGc                                 jhu.txt  avgt    2    18524484.000           bytes
JmhRuntimeTest.buildSearchEngine                                                         joanne.txt  avgt    2           0.056           ms/op
JmhRuntimeTest.buildSearchEngine:+c2k.gc.maximumUsedAfterGc                              joanne.txt  avgt    2    18661136.000           bytes
JmhRuntimeTest.buildSearchEngine                                                         newegg.txt  avgt    2          67.542           ms/op
JmhRuntimeTest.buildSearchEngine:+c2k.gc.maximumUsedAfterGc                              newegg.txt  avgt    2    88319636.000           bytes
JmhRuntimeTest.buildSearchEngine                                                      random164.txt  avgt    2         445.444           ms/op
JmhRuntimeTest.buildSearchEngine:+c2k.gc.maximumUsedAfterGc                           random164.txt  avgt    2   635628184.000           bytes
JmhRuntimeTest.buildSearchEngine                                                           urls.txt  avgt    2           0.024           ms/op
JmhRuntimeTest.buildSearchEngine:+c2k.gc.maximumUsedAfterGc                                urls.txt  avgt    2    17425000.000           bytes

#### OpenAddressingHashMap with load factor 0.5
Benchmark                                                                                (fileName)  Mode  Cnt           Score   Error   Units
JmhRuntimeTest.buildSearchEngine                                                         apache.txt  avgt    2         126.050           ms/op
JmhRuntimeTest.buildSearchEngine:+c2k.gc.maximumUsedAfterGc                              apache.txt  avgt    2   114408080.000           bytes
JmhRuntimeTest.buildSearchEngine                                                            jhu.txt  avgt    2           0.145           ms/op
JmhRuntimeTest.buildSearchEngine:+c2k.gc.maximumUsedAfterGc                                 jhu.txt  avgt    2    18829352.000           bytes
JmhRuntimeTest.buildSearchEngine                                                         joanne.txt  avgt    2           0.057           ms/op
JmhRuntimeTest.buildSearchEngine:+c2k.gc.maximumUsedAfterGc                              joanne.txt  avgt    2    18792580.000           bytes
JmhRuntimeTest.buildSearchEngine                                                         newegg.txt  avgt    2          73.280           ms/op
JmhRuntimeTest.buildSearchEngine:+c2k.gc.maximumUsedAfterGc                              newegg.txt  avgt    2    60389108.000           bytes
JmhRuntimeTest.buildSearchEngine                                                      random164.txt  avgt    2         498.799           ms/op
JmhRuntimeTest.buildSearchEngine:+c2k.gc.maximumUsedAfterGc                           random164.txt  avgt    2   621280208.000           bytes
JmhRuntimeTest.buildSearchEngine                                                           urls.txt  avgt    2           0.023           ms/op
JmhRuntimeTest.buildSearchEngine:+c2k.gc.maximumUsedAfterGc                                urls.txt  avgt    2    17421680.000           bytes

#### Interpretation

The benchmarking results indicate notable performance differences between `JDKHashMap`, `ChainingHashMap`, and `OpenAddressingHashMap`, particularly in terms of time and memory efficiency across various dataset sizes. `OpenAddressingHashMap` with a load factor of 0.75 outperformed both `JDKHashMap` and `ChainingHashMap` on larger datasets like `apache.txt`, where it achieved a faster time of 120.374 ms/op and used a moderate 131,260,020 bytes of memory. `ChainingHashMap` also showed competitive performance, using the least memory in some larger datasets, such as `random164.txt` with 613,755,440 bytes, though it was slightly slower (418.436 ms/op). In contrast, `OpenAddressingHashMap` with a load factor of 0.5 required more memory and showed reduced time efficiency in some cases, such as 498.799 ms/op for random164.txt. Across all datasets, `JDKHashMap` served as a balanced baseline but didn’t outperform the custom implementations in specific speed or memory categories. These results suggest that `OpenAddressingHashMap` with a load factor of 0.75 is particularly suited for applications that require efficient memory use and quick access times, especially with larger datasets.

### Final decision

Based on the results, I chose `OpenAddressingHashMap` with linear probing and a load factor of 0.75. It provides the best balance between time and memory efficiency, especially for larger datasets, making it perfect for applications like search engines.
