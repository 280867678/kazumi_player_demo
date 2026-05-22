import 'dart:io';

import 'package:flutter/material.dart';
import 'package:flutter/services.dart';
import 'package:hive_ce_flutter/adapters.dart';
import 'package:kazumi_player_demo/player/player_controller.dart';
import 'package:kazumi_player_demo/video/sarmay_player.dart';


import 'package:kazumi_player_demo/utils/storage.dart';
import 'package:kazumi_player_demo/video/video_page.dart';
// import 'package:kazumi_player_demo/video/video_controller.dart';

import 'package:media_kit/media_kit.dart';
import 'package:path_provider/path_provider.dart';
import 'package:media_kit/media_kit.dart';
Future<void> main() async {
  WidgetsFlutterBinding.ensureInitialized();
  await ensurePlayerInitialized();


  // MediaKit.ensureInitialized();
  // try {
  //   final hivePath = '${(await getApplicationSupportDirectory()).path}/hive';
  // await Hive.initFlutter(hivePath);
  // await GStorage.init();
  // } catch (e) {
  // // Log the error for debugging (if logger is available)
  // debugPrint('Storage initialization failed: $e');
  // }

  if (Platform.isAndroid || Platform.isIOS) {
    SystemChrome.setEnabledSystemUIMode(SystemUiMode.edgeToEdge);
    SystemChrome.setSystemUIOverlayStyle(const SystemUiOverlayStyle(
      systemNavigationBarColor: Colors.transparent,
      systemNavigationBarDividerColor: Colors.transparent,
      statusBarColor: Colors.transparent,
    ));
  }
  runApp(const MyApp());
}

class MyApp extends StatelessWidget {
  const MyApp({super.key});

  // This widget is the root of your application.
  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      debugShowCheckedModeBanner: false,
      title: 'Flutter Demo',
      theme: ThemeData(
        // This is the theme of your application.
        //
        // TRY THIS: Try running your application with "flutter run". You'll see
        // the application has a purple toolbar. Then, without quitting the app,
        // try changing the seedColor in the colorScheme below to Colors.green
        // and then invoke "hot reload" (save your changes or press the "hot
        // reload" button in a Flutter-supported IDE, or press "r" if you used
        // the command line to start the app).
        //
        // Notice that the counter didn't reset back to zero; the application
        // state is not lost during the reload. To reset the state, use hot
        // restart instead.
        //
        // This works for code too, not just values: Most code changes can be
        // tested with just a hot reload.
        colorScheme: ColorScheme.fromSeed(seedColor: Colors.deepPurple),
        useMaterial3: true,
      ),
      home: const MyHomePage(title: 'Flutter Demo Home Page'),
    );
  }
}

class MyHomePage extends StatefulWidget {
  const MyHomePage({super.key, required this.title});

  // This widget is the home page of your application. It is stateful, meaning
  // that it has a State object (defined below) that contains fields that affect
  // how it looks.

  // This class is the configuration for the state. It holds the values (in this
  // case the title) provided by the parent (in this case the App widget) and
  // used by the build method of the State. Fields in a Widget subclass are
  // always marked "final".

  final String title;

  @override
  State<MyHomePage> createState() => _MyHomePageState();
}

class _MyHomePageState extends State<MyHomePage> {
  int _counter = 0;
  final PlayerController playerController = PlayerController();

  final params = PlaybackInitParams(
    videoUrl: 'https://cnvod.jimxtc.com/20260504/18941_6de7c6c7/3000k/hls/mixed.m3u8',
    // offset: 0,
    // isLocalPlayback: false,
    // bangumiId: 123,
    // pluginName: "currentPlugin.name",
    // episode: currentEpisode,
    // httpHeaders: {
    //   'user-agent':Utils.getRandomUA(),
    //   // if (currentPlugin.referer.isNotEmpty)
    //   //   'referer': currentPlugin.referer,
    // },
    // adBlockerEnabled: false,
    episodeTitle: "测试视频",
    // referer: '',
    // currentRoad: currentRoad,
    // coverUrl: 'coverUrl',
    // bangumiName: 'bangumiName',
  );


  final TextEditingController _urlController = TextEditingController();
  void _play(String url) {
    if (url.isEmpty) return;

    playerController.mediaPlayer?.open(Media(url), play: true);
  }
  void _incrementCounter() {
    setState(() {
      // This call to setState tells the Flutter framework that something has
      // changed in this State, which causes it to rerun the build method below
      // so that the display can reflect the updated values. If we changed
      // _counter without calling setState(), then the build method would not be
      // called again, and so nothing would appear to happen.
      _counter++;
    });
  }

  @override
  Widget build(BuildContext context) {
    // This method is rerun every time setState is called, for instance as done
    // by the _incrementCounter method above.
    //
    // The Flutter framework has been optimized to make rerunning build methods
    // fast, so that you can just rebuild anything that needs updating rather
    // than having to individually change instances of widgets.
    return Scaffold(
      appBar: AppBar(
        // TRY THIS: Try changing the color here to a specific color (to
        // Colors.amber, perhaps?) and trigger a hot reload to see the AppBar
        // change color while the other colors stay the same.
        backgroundColor: Theme.of(context).colorScheme.inversePrimary,
        // Here we take the value from the MyHomePage object that was created by
        // the App.build method, and use it to set our appbar title.
        title: Text(widget.title),
      ),
      body: Center(
        // Center is a layout widget. It takes a single child and positions it
        // in the middle of the parent.
        child: Column(
          // Column is also a layout widget. It takes a list of children and
          // arranges them vertically. By default, it sizes itself to fit its
          // children horizontally, and tries to be as tall as its parent.
          //
          // Column has various properties to control how it sizes itself and
          // how it positions its children. Here we use mainAxisAlignment to
          // center the children vertically; the main axis here is the vertical
          // axis because Columns are vertical (the cross axis would be
          // horizontal).
          //
          // TRY THIS: Invoke "debug painting" (choose the "Toggle Debug Paint"
          // action in the IDE, or press "p" in the console), to see the
          // wireframe for each widget.
          mainAxisAlignment: MainAxisAlignment.center,
          children: <Widget>[

            TextField(
              controller: _urlController,
              decoration: InputDecoration(
                labelText: '视频地址',
                hintText: '输入视频URL (http/https/m3u8/mp4)',
                border: const OutlineInputBorder(),
                suffixIcon: IconButton(
                  icon: const Icon(Icons.clear),
                  onPressed: () => _urlController.clear(),
                ),
              ),
              onSubmitted: _play,
            ),
            ElevatedButton(
              onPressed: () {
                // 1. 创建播放器控制器（你项目的核心控制器）
                // final videoController = VideoPageController();
                // 2. 可以在这里初始化番剧/离线视频信息（可选）
                // videoController.initXXX();

                // 3. 跳转并传入控制器
                // Navigator.push(
                //   context,
                //   MaterialPageRoute(
                //     builder: (context) => VideoPage(
                //       // 传入你之前定义的所有必需参数（对应PlayerItem的参数）
                //
                //     ),
                //   ),
                // );
              },
              child: const Text('跳转播放器'),
            ),

            Container(
              height: 260,
              child: AspectRatio(
                aspectRatio: 16 / 9,
                child: SarmayPlayer(
                  playlist: params, playerController: playerController,
                ),
              ),
            ),


            const Text(
              'You have pushed the button this many times:',
            ),
            Text(
              '$_counter',
              style: Theme.of(context).textTheme.headlineMedium,
            ),
          ],
        ),
      ),
      floatingActionButton: FloatingActionButton(
        onPressed: _incrementCounter,
        tooltip: 'Increment',
        child: const Icon(Icons.add),
      ), // This trailing comma makes auto-formatting nicer for build methods.
    );
  }
}
