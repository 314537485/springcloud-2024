package com.pgf;

import cn.hutool.json.JSONObject;
import com.alibaba.nacos.api.NacosFactory;
import com.alibaba.nacos.api.PropertyKeyConst;
import com.alibaba.nacos.api.config.ConfigService;
import com.alibaba.nacos.api.naming.NamingService;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.*;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import java.util.*;

/**
 * nacos获取配置信息
 */
@SpringBootTest
@Slf4j
class NacosConfigSearchV2 {

	@Autowired
	private RestTemplate restTemplate;

	// nacos服务器地址
	private final String serverAddr = "http://localhost:8848";
	// 用户名
	private final String username = "nacos";
	// 密码
	private final String password = "nacos#666#";
	// 命名空间ID
	private final String namespaceId = "cloud-2024";
	// 配置分组名称
	private final String group = "DEFAULT_GROUP";
	// 配置文件dataId(一般和服务名称一致，配置文件的唯一标识)
	private final String dataId = "cloud-payment-service-dev.yaml";
	// 要搜索的字符串
	private final String searchString = "mysql";
	// 配置列表
	private final List<String> configList = Arrays.asList("cloud-payment-service-nacos.yaml", "cloud-payment-service-dev.yaml");

	/**
	 * 方式一：通过 OpenAPI 获取所有配置信息
	 */
	@Test
	void openApi() throws Exception {
		String accessToken = getAccessToken();
		// 存在目标字符串的dataId
		StringJoiner sj = new StringJoiner(",");

		// 循环所有配置项
		for (String dataId : configList) {
			// 配置信息
			String configInfo = getConfigInfoByApi(accessToken, namespaceId, group, dataId);
			if (configInfo != null && configInfo.contains(searchString)) {
				sj.add(dataId);
				log.info("在配置中找到字符串，dataId:{},目标字符串:{}", dataId, searchString);
			}
		}

	}

	/**
	 * 通过OpenAPI获取所有配置信息
	 *
	 * @return DataId 列表
	 */
	public String getConfigInfoByApi(String accessToken, String namespaceId, String group, String dataId) {
		try {

			// nacos v2.x 版本接口路径【/nacos/v2/cs/config】
			// nacos v2.x 版本接口路径【/nacos/v1/cs/configs】
			String url = String.format("%s/nacos/v2/cs/config?namespaceId=%s&group=%s&dataId=%s",
					serverAddr, namespaceId, group, dataId);

			// 创建 HttpHeaders 对象
			HttpHeaders headers = new HttpHeaders();
			headers.set("accessToken", accessToken);
			headers.setContentType(MediaType.APPLICATION_JSON);

			// 创建 HttpEntity 包装请求头
			HttpEntity<String> entity = new HttpEntity<>(headers);

			// 使用 exchange 方法发送请求
			ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, entity, String.class);

			JSONObject jsonObject = new JSONObject(response.getBody());
			return jsonObject.getStr("data");
		} catch (Exception e) {
			throw new RuntimeException("获取 DataId 列表失败", e);
		}
	}

	/**
	 * 获取token
	 */
	private String getAccessToken() throws Exception {
		String url = String.format("%s/nacos/v1/auth/users/login", serverAddr);
		MultiValueMap<String, String> params = new LinkedMultiValueMap<>();
		params.add("username", username);
		params.add("password", password);

		HttpHeaders headers = new HttpHeaders();
		headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

		HttpEntity<MultiValueMap<String, String>> request = new HttpEntity<>(params, headers);
		ResponseEntity<String> response = restTemplate.postForEntity(url, request, String.class);
		JSONObject jsonObject = new JSONObject(response.getBody());
		System.out.println("登录返回结果：" + jsonObject);
		/*
		 * # 第一步：获取访问令牌
			curl -X POST 'http://localhost:8848/nacos/v1/auth/login' \
			  -d 'username=nacos&password=nacos'

			# 响应示例
			{
			  "accessToken": "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJuYWNvcyIsImV4cCI6MTYxMjUwNTg3NX0.mKqD5bJ3FvZQrH7pXzQh7WzQh7WzQh7WzQh7WzQh7Wz",
			  "loginUser": "nacos",
			  "expire": 18000
			}

			# 第二步：使用 accessToken 请求配置接口
			curl -X GET 'http://localhost:8848/nacos/v2/cs/config?namespaceId=&group=DEFAULT_GROUP&dataId=test.properties' \
			  -H 'accessToken: eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJuYWNvcyIsImV4cCI6MTYxMjUwNTg3NX0.mKqD5bJ3FvZQrH7pXzQh7WzQh7WzQh7WzQh7WzQh7Wz'
		 */

		/*
		 * /nacos/v1/auth/users/login
		 * 获取accessToken返回结果：
		 * { "accessToken":"eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJuYWNvcyIsImV4cCI6MTc2MzM2NDA5NH0.SAeVIGfBh2ehCgMb2CWgh8ONMOcbE5UiDvxQspjEACo",
		 *   "tokenTtl":18000,
		 *   "globalAdmin":true,
		 *   "username":"nacos"
		 * }
		 */
		return jsonObject.getStr("accessToken");
	}

	/**
	 * 方式二：通过 Java SDK 获取所有配置信息
	 */
	@Test
	void javaSDK() throws Exception {

		Properties properties = new Properties();
		properties.put("username", username);
		properties.put("password", password);
		// 指定Nacos-Server的地址
		properties.put(PropertyKeyConst.SERVER_ADDR, serverAddr);
		// 指定Nacos-SDK的命名空间
		properties.setProperty(PropertyKeyConst.NAMESPACE, namespaceId);

		// 初始化配置中心的Nacos Java SDK
		ConfigService configService = NacosFactory.createConfigService(properties);

		// 初始化配置中心的Nacos Java SDK
		NamingService namingService = NacosFactory.createNamingService(properties);

		// 存在目标字符串的dataId
		StringJoiner sj = new StringJoiner(",");

		// 循环所有配置项
		for (String dataId : configList) {
			// timeout读取配置超时时间，单位 ms，推荐值 3000
			long timeout = 3000L;
			// 配置信息
			String configInfo = configService.getConfig(dataId, group, timeout);
			// 判断该配置文件中是否包含【要搜索的字符串】
			if (configInfo != null && configInfo.contains(searchString)) {
				sj.add(dataId);
				log.info("在配置中找到字符串，dataId:{},目标字符串:{}", dataId, searchString);
			}
		}
		log.info("在配置中找到字符串的dataId列表:{}", sj);
	}

}
