package com.example.shop.data.repository

import com.example.shop.data.model.*

object MockData {
    val banners = listOf(
        Banner("1", "https://images.unsplash.com/photo-1607082348824-0a96f2a4b9da?w=800&h=400&fit=crop", "夏日大促", "sale"),
        Banner("2", "https://images.unsplash.com/photo-1531297484001-80022131f5a1?w=800&h=400&fit=crop", "新品上市", "new"),
        Banner("3", "https://images.unsplash.com/photo-1556742049-0cfed4f6a45d?w=800&h=400&fit=crop", "限时抢购", "flash")
    )

    val categories = listOf(
        Category("1", "手机数码", "📱", listOf(
            SubCategory("1-1", "手机"),
            SubCategory("1-2", "平板"),
            SubCategory("1-3", "笔记本")
        )),
        Category("2", "电脑办公", "💻", listOf(
            SubCategory("2-1", "台式机"),
            SubCategory("2-2", "显示器"),
            SubCategory("2-3", "外设")
        )),
        Category("3", "家用电器", "🏠", listOf(
            SubCategory("3-1", "空调"),
            SubCategory("3-2", "冰箱"),
            SubCategory("3-3", "洗衣机")
        )),
        Category("4", "服饰鞋包", "👗", listOf(
            SubCategory("4-1", "男装"),
            SubCategory("4-2", "女装"),
            SubCategory("4-3", "运动")
        )),
        Category("5", "美妆护肤", "💄", listOf(
            SubCategory("5-1", "面部护理"),
            SubCategory("5-2", "彩妆"),
            SubCategory("5-3", "香水")
        )),
        Category("6", "食品生鲜", "🍎", listOf(
            SubCategory("6-1", "水果"),
            SubCategory("6-2", "蔬菜"),
            SubCategory("6-3", "肉类")
        )),
        Category("7", "母婴用品", "👶", listOf(
            SubCategory("7-1", "奶粉"),
            SubCategory("7-2", "纸尿裤"),
            SubCategory("7-3", "玩具")
        )),
        Category("8", "家居家装", "🛋️", listOf(
            SubCategory("8-1", "家具"),
            SubCategory("8-2", "家纺"),
            SubCategory("8-3", "灯具")
        ))
    )

    val products = listOf(
        Product(
            id = "1",
            name = "iPhone 15 Pro Max 256GB",
            description = "全新iPhone 15 Pro Max，搭载A17 Pro芯片，钛金属设计，专业级相机系统",
            price = 9999.0,
            originalPrice = 10999.0,
            image = "https://images.unsplash.com/photo-1695048133142-1a20484d2569?w=400&h=400&fit=crop",
            images = listOf(
                "https://images.unsplash.com/photo-1695048133142-1a20484d2569?w=400&h=400&fit=crop",
                "https://images.unsplash.com/photo-1592750475338-74b7b21085ab?w=400&h=400&fit=crop",
                "https://images.unsplash.com/photo-1510557880182-3d4d3cba35a5?w=400&h=400&fit=crop"
            ),
            category = "手机数码",
            sales = 5680,
            rating = 4.9,
            reviews = 1256,
            stock = 100,
            specs = listOf(
                ProductSpec("颜色", listOf("原色钛金属", "蓝色钛金属", "白色钛金属", "黑色钛金属")),
                ProductSpec("存储容量", listOf("256GB", "512GB", "1TB"))
            )
        ),
        Product(
            id = "2",
            name = "MacBook Pro 14英寸 M3芯片",
            description = "Apple M3芯片，14英寸Liquid Retina XDR显示屏，18GB统一内存",
            price = 14999.0,
            originalPrice = 16499.0,
            image = "https://images.unsplash.com/photo-1517336714731-489689fd1ca8?w=400&h=400&fit=crop",
            images = listOf(
                "https://images.unsplash.com/photo-1517336714731-489689fd1ca8?w=400&h=400&fit=crop",
                "https://images.unsplash.com/photo-1541807084-5c52b6b3adef?w=400&h=400&fit=crop"
            ),
            category = "电脑办公",
            sales = 2340,
            rating = 4.8,
            reviews = 890,
            stock = 50,
            specs = listOf(
                ProductSpec("颜色", listOf("深空灰色", "银色")),
                ProductSpec("内存", listOf("18GB", "36GB"))
            )
        ),
        Product(
            id = "3",
            name = "AirPods Pro 第二代",
            description = "主动降噪，自适应音频，个性化空间音频，MagSafe充电盒",
            price = 1899.0,
            originalPrice = 1999.0,
            image = "https://images.unsplash.com/photo-1606220588913-b3aacb4d2f46?w=400&h=400&fit=crop",
            images = listOf(
                "https://images.unsplash.com/photo-1606220588913-b3aacb4d2f46?w=400&h=400&fit=crop"
            ),
            category = "手机数码",
            sales = 8920,
            rating = 4.9,
            reviews = 3420,
            stock = 200
        ),
        Product(
            id = "4",
            name = "Sony WH-1000XM5 头戴式降噪耳机",
            description = "行业领先的降噪技术，30小时续航，舒适佩戴体验",
            price = 2499.0,
            originalPrice = 2999.0,
            image = "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=400&h=400&fit=crop",
            images = listOf(
                "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=400&h=400&fit=crop"
            ),
            category = "手机数码",
            sales = 4560,
            rating = 4.7,
            reviews = 1890,
            stock = 150,
            specs = listOf(
                ProductSpec("颜色", listOf("黑色", "银色", "蓝色"))
            )
        ),
        Product(
            id = "5",
            name = "戴森 V15 无线吸尘器",
            description = "激光探测灰尘，压电式传感器，自动调节吸力",
            price = 5490.0,
            originalPrice = 5990.0,
            image = "https://images.unsplash.com/photo-1558317374-067fb5f30001?w=400&h=400&fit=crop",
            images = listOf(
                "https://images.unsplash.com/photo-1558317374-067fb5f30001?w=400&h=400&fit=crop"
            ),
            category = "家用电器",
            sales = 1230,
            rating = 4.8,
            reviews = 567,
            stock = 80
        ),
        Product(
            id = "6",
            name = "Nike Air Max 270 运动鞋",
            description = "经典气垫技术，透气网面鞋面，舒适缓震体验",
            price = 899.0,
            originalPrice = 1299.0,
            image = "https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=400&h=400&fit=crop",
            images = listOf(
                "https://images.unsplash.com/photo-1542291026-7eec264c27ff?w=400&h=400&fit=crop",
                "https://images.unsplash.com/photo-1460353581641-37baddab0fa2?w=400&h=400&fit=crop"
            ),
            category = "服饰鞋包",
            sales = 15670,
            rating = 4.6,
            reviews = 4560,
            stock = 300,
            specs = listOf(
                ProductSpec("颜色", listOf("红色", "黑色", "白色")),
                ProductSpec("尺码", listOf("39", "40", "41", "42", "43", "44"))
            )
        ),
        Product(
            id = "7",
            name = "SK-II 神仙水 230ml",
            description = "含超过90%的PITERA™精华，改善肌肤质感，提亮肤色",
            price = 1540.0,
            originalPrice = 1790.0,
            image = "https://images.unsplash.com/photo-1620916566398-39f1143ab7be?w=400&h=400&fit=crop",
            images = listOf(
                "https://images.unsplash.com/photo-1620916566398-39f1143ab7be?w=400&h=400&fit=crop"
            ),
            category = "美妆护肤",
            sales = 9870,
            rating = 4.9,
            reviews = 6780,
            stock = 250
        ),
        Product(
            id = "8",
            name = "澳洲进口牛排套餐 10片装",
            description = "精选澳洲谷饲牛肉，原切非拼接，肉质鲜嫩多汁",
            price = 299.0,
            originalPrice = 399.0,
            image = "https://images.unsplash.com/photo-1600891964092-4316c288032e?w=400&h=400&fit=crop",
            images = listOf(
                "https://images.unsplash.com/photo-1600891964092-4316c288032e?w=400&h=400&fit=crop"
            ),
            category = "食品生鲜",
            sales = 23450,
            rating = 4.7,
            reviews = 8900,
            stock = 500
        ),
        Product(
            id = "9",
            name = "小米电视 65英寸 4K超高清",
            description = "4K超高清屏幕，MEMC运动补偿，Dolby Vision & Atmos",
            price = 2999.0,
            originalPrice = 3499.0,
            image = "https://images.unsplash.com/photo-1593359677879-a4bb92f829d1?w=400&h=400&fit=crop",
            images = listOf(
                "https://images.unsplash.com/photo-1593359677879-a4bb92f829d1?w=400&h=400&fit=crop"
            ),
            category = "家用电器",
            sales = 6780,
            rating = 4.8,
            reviews = 2340,
            stock = 120
        ),
        Product(
            id = "10",
            name = "优衣库 轻薄羽绒服",
            description = "高级轻羽绒，便携收纳，保暖透气，多色可选",
            price = 499.0,
            originalPrice = 799.0,
            image = "https://images.unsplash.com/photo-1591047139829-d91aecb6caea?w=400&h=400&fit=crop",
            images = listOf(
                "https://images.unsplash.com/photo-1591047139829-d91aecb6caea?w=400&h=400&fit=crop",
                "https://images.unsplash.com/photo-1539533018447-63fcce2678e3?w=400&h=400&fit=crop"
            ),
            category = "服饰鞋包",
            sales = 34560,
            rating = 4.5,
            reviews = 12340,
            stock = 1000,
            specs = listOf(
                ProductSpec("颜色", listOf("橙色", "蓝色", "黑色", "粉色")),
                ProductSpec("尺码", listOf("S", "M", "L", "XL", "XXL"))
            )
        )
    )

    val communityPosts = listOf(
        CommunityPost(
            id = "1",
            author = User("u1", "时尚达人Amy", "138****8888", "amy@example.com", "https://images.unsplash.com/photo-1494790108377-be9c29b29330?w=100&h=100&fit=crop"),
            images = listOf(
                "https://images.unsplash.com/photo-1515886657613-9f3515b0c78f?w=600&h=600&fit=crop",
                "https://images.unsplash.com/photo-1483985988355-763728e1935b?w=600&h=600&fit=crop"
            ),
            content = "今日穿搭分享！这套秋季搭配真的太喜欢了，简约又不失个性～ #秋季穿搭 #日常搭配",
            likes = 1234,
            comments = 89,
            publishTime = System.currentTimeMillis() - 3600000,
            tags = listOf("秋季穿搭", "日常搭配")
        ),
        CommunityPost(
            id = "2",
            author = User("u2", "科技测评君", "139****9999", "tech@example.com", "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?w=100&h=100&fit=crop"),
            images = listOf(
                "https://images.unsplash.com/photo-1526170375885-4d8ecf77b99f?w=600&h=600&fit=crop",
                "https://images.unsplash.com/photo-1505740420928-5e560c06d30e?w=600&h=600&fit=crop",
                "https://images.unsplash.com/photo-1546868871-af0de0ae72be?w=600&h=600&fit=crop"
            ),
            content = "新入手的数码好物分享，性价比超高！强烈推荐给大家 #数码好物 #科技生活",
            likes = 2345,
            comments = 156,
            publishTime = System.currentTimeMillis() - 7200000,
            tags = listOf("数码好物", "科技生活")
        ),
        CommunityPost(
            id = "3",
            author = User("u3", "美食探店员", "137****7777", "food@example.com", "https://images.unsplash.com/photo-1438761681033-6461ffad8d80?w=100&h=100&fit=crop"),
            images = listOf(
                "https://images.unsplash.com/photo-1504674900247-0877df9cc836?w=600&h=600&fit=crop",
                "https://images.unsplash.com/photo-1565299624946-b28f40a0ae38?w=600&h=600&fit=crop"
            ),
            content = "发现一家超棒的餐厅，环境优雅，味道一级棒！周末约起来～ #美食探店 #周末去哪吃",
            likes = 3456,
            comments = 234,
            publishTime = System.currentTimeMillis() - 10800000,
            tags = listOf("美食探店", "周末去哪吃")
        )
    )

    fun getProductsByCategory(category: String): List<Product> {
        return products.filter { it.category == category }
    }

    fun searchProducts(query: String): List<Product> {
        return products.filter {
            it.name.contains(query, ignoreCase = true) ||
                    it.description.contains(query, ignoreCase = true)
        }
    }
}
