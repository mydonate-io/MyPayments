# MyPayments - Donate Plugin
A plugin for Minecraft that automatically issues purchases to players after successful payment on the site through the MyPayments payment system.

## Installation
1. Download the latest version from https://mydonate.io
2. Place the JAR file into your server's `plugins/` folder
3. Restart the server or run `/plugman load`
4. Configure `config.yml` according to your needs

## Requirements

- **Java 8** or higher
- Spigot 1.12.2+ (or any fork)
- **Store** at https://mydonate.io

## Building
```
mvn clean package
```

## Using MyPayments

To use this plugin in your project, first add MyPayments as a dependency or soft dependency to your plugin.yml file:
```yaml
depend: [ MyPayments ]
```
Next, add as a dependency to your pom file:

### Repository:
```xml
<repositories>
    <repository>
        <id>jitpack.io</id>
        <url>https://jitpack.io</url>
    </repository>
</repositories>
```
### Dependency:
```xml
<dependency>
    <groupId>com.github.mydonate-io</groupId>
    <artifactId>MyPayments</artifactId>
    <version>version</version> <!-- Use the latest version -->
    <scope>provided</scope>
</dependency>
```
To work with the plugin API, use:

```
io.mydonate.mypayments.api.MyPaymentsApi
```