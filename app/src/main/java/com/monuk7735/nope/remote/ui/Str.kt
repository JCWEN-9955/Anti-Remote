package com.monuk7735.nope.remote.ui

import com.monuk7735.nope.remote.androidtv.protocol.AndroidTvClient.ErrorReason
import com.monuk7735.nope.remote.integrated.L

/** Every text of the app: Traditional Chinese, Simplified Chinese, English. */
object Str {
    // Common
    val about = L("關於", "关于", "About")
    val add = L("新增", "添加", "Add")
    val address = L("IP 位址", "IP 地址", "IP address")
    val automatic = L("自動", "自动", "Automatic")
    val back = L("返回", "返回", "Back")
    val cancel = L("取消", "取消", "Cancel")
    val clear = L("清除", "清除", "Clear")
    val connect = L("連線", "连接", "Connect")
    val create = L("建立", "创建", "Create")
    val dark = L("深色", "深色", "Dark")
    val delete = L("刪除", "删除", "Delete")
    val details = L("詳細資料", "详细信息", "Details")
    val discard = L("捨棄", "放弃", "Discard")
    val done = L("完成", "完成", "Done")
    val download = L("下載", "下载", "Download")
    val edit = L("編輯", "编辑", "Edit")
    val followSystem = L("跟隨系統", "跟随系统", "Follow system")
    val less = L("減少「%s」", "减少“%s”", "Decrease %s")
    val light = L("淺色", "浅色", "Light")
    val more = L("增加「%s」", "增加“%s”", "Increase %s")
    val moveDown = L("下移", "下移", "Move down")
    val moveUp = L("上移", "上移", "Move up")
    val name = L("名稱", "名称", "Name")
    val next = L("下一個", "下一个", "Next")
    val previous = L("上一個", "上一个", "Previous")
    val run = L("執行", "运行", "Run")
    val save = L("儲存", "保存", "Save")
    val search = L("搜尋", "搜索", "Search")
    val selected = L("已選取", "已选择", "Selected")
    val send = L("發射", "发射", "Send")
    val settings = L("設定", "设置", "Settings")
    val stop = L("停止", "停止", "Stop")
    val tryAgain = L("再試一次", "重试", "Try again")
    val tryIt = L("試按", "试按", "Try it")
    val update = L("更新", "更新", "Update")
    val deleteTitle = L("刪除「%s」？", "删除“%s”？", "Delete “%s”?")
    val deleteText = L("刪除後無法復原。", "删除后无法恢复。", "This cannot be undone.")
    val deleteName = L("刪除「%s」", "删除“%s”", "Delete %s")
    val removeName = L("移除「%s」", "移除“%s”", "Remove %s")
    val discardTitle = L("捨棄變更？", "放弃更改？", "Discard changes?")
    val discardText = L(
        "你對配置所做的變更尚未儲存。",
        "你对布局所做的更改尚未保存。",
        "Your changes to the layout have not been saved.",
    )

    // Devices and connection
    val box = L("電視盒子", "电视盒子", "TV box")
    val tv = L("電視", "电视", "TV")
    val deviceSettings = L("裝置設定", "设备设置", "Device settings")
    val boxSetup = L("設定電視盒子", "设置电视盒子", "Set up TV box")
    val tvSetup = L("設定電視", "设置电视", "Set up TV")
    val switchOnly = L("只切換，不發射訊號", "仅切换，不发射信号", "Switch without sending a signal")
    val controlByWifi = L.same("Wi-Fi")
    val controlByIr = L("紅外線", "红外", "Infrared")
    val statusInfrared = L("紅外線控制", "红外控制", "Infrared")
    val statusNotSetUp = L("尚未設定", "尚未设置", "Not set up")
    val statusConnected = L("已連線", "已连接", "Connected")
    val statusConnecting = L("連線中", "连接中", "Connecting")
    val statusNeedsPairing = L("需要配對", "需要配对", "Needs pairing")
    val statusOffline = L("未連線", "未连接", "Offline")
    val setUp = L("設定", "设置", "Set up")
    val pair = L("配對", "配对", "Pair")
    val reconnect = L("重新連線", "重新连接", "Reconnect")
    val setupBoxTitle = L("連接你的電視盒子", "连接你的电视盒子", "Connect your TV box")
    val setupTvTitle = L("連接你的電視", "连接你的电视", "Connect your TV")
    val setupText = L(
        "連上同一個 Wi-Fi，就能自動找到它。",
        "连上同一个 Wi-Fi，就能自动找到它。",
        "With your phone and the device on the same Wi-Fi, it is found automatically.",
    )
    val findDevice = L("尋找裝置", "查找设备", "Find device")
    val useInfrared = L("改用紅外線", "改用红外", "Use infrared")
    val brand = L("品牌", "品牌", "Brand")
    val nearbyDevices = L("附近的裝置", "附近的设备", "Nearby devices")
    val searchingDevices = L(
        "正在搜尋同一個 Wi-Fi 上的裝置…",
        "正在搜索同一个 Wi-Fi 上的设备…",
        "Looking for devices on your Wi-Fi…",
    )
    val noDevicesFound = L(
        "找不到裝置。請確認電視已開機，並連上同一個 Wi-Fi。",
        "找不到设备。请确认电视已开机，并连上同一个 Wi-Fi。",
        "No devices found. Check that your TV is on and uses the same Wi-Fi.",
    )
    val searchAgain = L("重新搜尋", "重新搜索", "Search again")
    val enterAddress = L("或輸入 IP 位址", "或输入 IP 地址", "Or enter an IP address")
    val pairAgain = L("重新配對", "重新配对", "Pair again")
    val boxPluggedInto = L(
        "盒子接在電視的哪個 HDMI？",
        "盒子接在电视的哪个 HDMI？",
        "Which HDMI port is the box plugged into?",
    )
    val irCodesFrom = L("紅外線碼來源", "红外码来源", "Infrared codes")
    val builtInCodes = L("內建：%s", "内置：%s", "Built-in: %s")
    val noBuiltInCodes = L(
        "這個品牌沒有內建紅外線碼。請先在遙控器庫新增遙控器，再回到這裡選擇。",
        "这个品牌没有内置红外码。请先在遥控器库添加遥控器，再回到这里选择。",
        "There are no built-in codes for this brand. Add a remote to the library, then choose it here.",
    )
    val openLibrary = L("開啟遙控器庫", "打开遥控器库", "Open remote library")

    // Messages
    val noIrEmitter = L(
        "這支手機沒有紅外線發射器。Wi-Fi 控制不受影響。",
        "这部手机没有红外发射器。Wi-Fi 控制不受影响。",
        "This phone has no infrared emitter. Wi-Fi control still works.",
    )
    val noIrCodes = L("尚未選擇紅外線碼", "尚未选择红外码", "No infrared codes selected")
    val keyNotSupported = L(
        "這個裝置沒有「%s」的紅外線碼",
        "这个设备没有“%s”的红外码",
        "This device has no infrared code for %s",
    )
    val keyNotAvailable = L(
        "這個按鍵無法透過 Wi-Fi 使用",
        "这个按键无法通过 Wi-Fi 使用",
        "This key is not available over Wi-Fi",
    )
    val notSetUp = L("尚未設定裝置", "尚未设置设备", "No device set up yet")
    val stillConnecting = L("正在連線，請稍候", "正在连接，请稍候", "Still connecting")
    val notPaired = L("這支手機尚未配對", "这部手机尚未配对", "This phone is not paired")
    val offline = L("裝置未連線", "设备未连接", "The device is offline")
    val paired = L("配對成功", "配对成功", "Paired")
    val switchedWithoutSignal = L(
        "已切換到 %s，未發射訊號",
        "已切换到 %s，未发射信号",
        "Switched to %s without sending a signal",
    )
    val linkInvalid = L("這個連結無法使用", "这个链接无法使用", "This link cannot be used")
    val appsNeedWifi = L(
        "開啟 App 需要 Wi-Fi 控制",
        "打开应用需要 Wi-Fi 控制",
        "Opening apps needs Wi-Fi control",
    )
    val opening = L("正在開啟 %s", "正在打开 %s", "Opening %s")
    val typingNeedsWifi = L("輸入文字需要 Wi-Fi 控制", "输入文字需要 Wi-Fi 控制", "Typing needs Wi-Fi control")
    val textSent = L("已送出文字", "已发送文字", "Text sent")
    val voiceUnavailable = L(
        "這支手機沒有語音辨識，請改用打字",
        "这部手机没有语音识别，请改用打字",
        "This phone has no speech recognition. Type instead.",
    )
    val sendingAfterReconnect = L("重新連線後送出「%s」", "重新连接后发送“%s”", "Sending “%s” after reconnecting")
    val enterTextFirst = L("請先輸入文字", "请先输入文字", "Enter some text first")
    val searching = L("正在搜尋「%s」", "正在搜索“%s”", "Searching for “%s”")
    val nuvioOpening = L(
        "正在開啟 Nuvio 搜尋，請稍候",
        "正在打开 Nuvio 搜索，请稍候",
        "Opening the Nuvio search, please wait",
    )
    val nuvioByHand = L(
        "請在電視上選取 Nuvio 的搜尋框，文字會自動送出",
        "请在电视上选取 Nuvio 的搜索框，文字会自动发送",
        "Select the Nuvio search field on your TV. The text follows by itself.",
    )
    val typeNow = L("搜尋框已開啟，請輸入文字", "搜索框已打开，请输入文字", "The search field is open. Enter some text.")

    // Pairing
    val pairWith = L("與 %s 配對", "与 %s 配对", "Pair with %s")
    val askingForPin = L("正在請電視顯示配對碼…", "正在请电视显示配对码…", "Asking your TV for a code…")
    val enterPin = L(
        "輸入電視畫面上的 6 碼配對碼",
        "输入电视画面上的 6 位配对码",
        "Enter the 6-character code shown on your TV",
    )
    val pinWrong = L("配對碼不正確，請再輸入一次", "配对码不正确，请重新输入", "That code is not correct. Try again.")
    val pinExpired = L("配對碼已失效，請重新取得", "配对码已失效，请重新获取", "The code has expired. Request a new one.")
    val pairText = L(
        "配對後，這支手機就能控制這台電視。",
        "配对后，这部手机就能控制这台电视。",
        "After pairing, this phone can control the TV.",
    )
    val offlineText = L(
        "請確認電視已開機，並連上同一個 Wi-Fi。",
        "请确认电视已开机，并连上同一个 Wi-Fi。",
        "Check that your TV is on and uses the same Wi-Fi.",
    )

    // Keys
    val power = L("電源", "电源", "Power")
    val boxTag = L("盒", "盒", "BOX")
    val tvTag = L("視", "视", "TV")
    val wakeUpBox = L("喚醒盒子", "唤醒盒子", "Wake up box")
    val powerMenu = L("電源選單", "电源菜单", "Power menu")
    val powerOf = L("%s 電源", "%s 电源", "%s power")
    val powerBoth = L("同時開關電視和盒子", "同时开关电视和盒子", "Turn TV and box on or off")
    val mute = L("靜音", "静音", "Mute")
    val unmute = L("取消靜音", "取消静音", "Unmute")
    val home = L("首頁", "主页", "Home")
    val menu = L("選單", "菜单", "Menu")
    val input = L("輸入源", "输入源", "Input")
    val exit = L("離開", "退出", "Exit")
    val channel = L("頻道", "频道", "CH")
    val channelUp = L("下一個頻道", "下一个频道", "Channel up")
    val channelDown = L("上一個頻道", "上一个频道", "Channel down")
    val volume = L("音量", "音量", "Volume")
    val volumeUp = L("提高音量", "提高音量", "Volume up")
    val volumeDown = L("降低音量", "降低音量", "Volume down")
    val playPause = L("播放或暫停", "播放或暂停", "Play or pause")
    val rewind = L("倒轉", "快退", "Rewind")
    val fastForward = L("快轉", "快进", "Fast forward")
    val voice = L("語音", "语音", "Voice")
    val typeText = L("打字", "打字", "Type")
    val moreKeys = L("更多", "更多", "More")
    val numbers = L("數字鍵", "数字键", "Numbers")
    val otherKeys = L("其他按鍵", "其他按键", "Other keys")
    val chooseInput = L("選擇輸入源", "选择输入源", "Choose input")
    val shutter = L("快門", "快门", "Shutter")

    // Infrared tester and input switching
    val irTester = L("紅外線測試", "红外测试", "IR test")
    val irTesterText = L(
        "將手機對準%s，按下後看它有沒有反應。",
        "将手机对准%s，按下后看它有没有反应。",
        "Point your phone at the %s and check whether it responds.",
    )
    val sentCode = L("已發射：%s", "已发射：%s", "Sent: %s")
    val inputSwitching = L("切換到盒子", "切换到盒子", "Switching to the box")
    val stepThroughInputs = L("逐步切換輸入源", "逐步切换输入源", "Step through inputs")
    val stepThroughInputsDetail = L(
        "電視不支援直接切換 HDMI 時使用：輸入源 → 下 → OK",
        "电视不支持直接切换 HDMI 时使用：输入源 → 下 → OK",
        "For TVs that cannot switch to HDMI directly: Input → Down → OK",
    )
    val stepsDown = L("按「下」的次數", "按“下”的次数", "Times to press Down")
    val stepDelay = L("每一步的間隔", "每一步的间隔", "Delay between steps")
    val launchDelay = L("切換後開啟 App 的延遲", "切换后打开应用的延迟", "Delay before opening an app")
    val testSequence = L("測試切換", "测试切换", "Test the sequence")
    val whenBackToTv = L("切回電視時按下", "切回电视时按下", "When switching back to the TV, press")

    // Shortcuts
    val addShortcut = L("新增捷徑", "添加快捷方式", "Add shortcut")
    val editShortcuts = L("編輯捷徑", "编辑快捷方式", "Edit shortcuts")
    val moveEarlier = L("往前移", "往前移", "Move earlier")
    val moveLater = L("往後移", "往后移", "Move later")
    val otherApp = L("其他 App", "其他应用", "Another app")
    val linkOrPackage = L("連結或套件名稱", "链接或包名", "Link or package name")
    val customName = L("自訂名稱（選填）", "自定义名称（选填）", "Custom name (optional)")
    val chooseKey = L("選擇按鍵", "选择按键", "Choose a key")
    val openOnTv = L("在電視上開啟", "在电视上打开", "Open on TV")
    val signInOnTv = L("在電視上登入", "在电视上登录", "Sign in on your TV")
    val noBrowser = L("找不到瀏覽器", "找不到浏览器", "No browser found")
    val signedIn = L("已登入", "已登录", "Signed in")
    val notSignedIn = L("尚未登入", "尚未登录", "Not signed in")
    val markSignedIn = L("標記為已登入", "标记为已登录", "Mark as signed in")
    val clearSignIn = L("清除登入紀錄", "清除登录记录", "Clear sign-in record")
    val accountName = L("帳號備註（選填）", "账号备注（选填）", "Account note (optional)")
    val typeOnTv = L("輸入到電視", "输入到电视", "Type on TV")
    val accountNote = L(
        "帳號只存在這支手機。請勿在此填寫密碼。",
        "账号只存在这部手机。请勿在此填写密码。",
        "The account is stored only on this phone. Do not enter a password here.",
    )
    val liveTvTitle = L("第四台捷徑", "有线电视快捷方式", "Cable TV shortcut")
    val liveTvText = L(
        "選擇按下捷徑時要做什麼。每種盒子不同，可以先試按。",
        "选择按下快捷方式时要做什么。每种盒子不同，可以先试按。",
        "Choose what the shortcut does. Boxes differ, so try the options first.",
    )
    val liveTvDetect =
        L(
            "先用實體遙控器開一次第四台，它的 App 就會出現在這裡。",
            "先用实体遥控器打开一次有线电视，它的应用就会出现在这里。",
            "Open cable TV once with its own remote, and its app appears here.",
        )
    val appInFront = L("目前開啟的 App", "当前打开的应用", "App open right now")
    val liveTvKey = L("電視直播鍵", "电视直播键", "Live TV key")
    val liveTvGuide = L("節目表", "节目表", "Program guide")
    val liveTvLast = L("上一個頻道", "上一个频道", "Previous channel")
    val liveTvInput = L("盒子的輸入源", "盒子的输入源", "Input of the box")
    val liveTvHome = L("盒子首頁", "盒子主页", "Home screen of the box")
    val liveTvTuner = L("電視的數位頻道（紅外線）", "电视的数字频道（红外）", "Tuner of the TV (infrared)")

    // Search
    val searchHint = L(
        "送出文字，或直接在 App 中搜尋。",
        "发送文字，或直接在应用中搜索。",
        "Send text, or search in an app directly.",
    )
    val searchHintApp = L(
        "%s 已開啟，會直接在其中搜尋。",
        "%s 已打开，会直接在其中搜索。",
        "%s is open and will be searched directly.",
    )
    val searchHintField = L("電視上的輸入框已就緒。", "电视上的输入框已就绪。", "A text field is ready on your TV.")
    val searchPlaceholder = L("片名或關鍵字", "片名或关键字", "Title or keyword")
    val searchIn = L("在 App 中搜尋", "在应用中搜索", "Search in an app")
    val deleteOnTv = L("刪除一個字", "删除一个字", "Delete character")
    val voicePrompt = L("說出片名或關鍵字", "说出片名或关键字", "Say a title or keyword")

    // Library
    val library = L("遙控器庫", "遥控器库", "Remote library")
    val libraryDetail = L("其他裝置的遙控器與巨集", "其他设备的遥控器与宏", "Remotes for other devices, and macros")
    val remotes = L("遙控器", "遥控器", "Remotes")
    val macros = L("巨集", "宏", "Macros")
    val irRemotes = L("紅外線遙控器", "红外遥控器", "Infrared remotes")
    val wifiTvs = L("Wi-Fi 電視", "Wi-Fi 电视", "Wi-Fi TVs")
    val arrangeSections = L("調整區塊", "调整区块", "Arrange sections")
    val irRemote = L("紅外線遙控器", "红外遥控器", "Infrared remote")
    val irRemoteDetail = L(
        "從社群資料庫選擇，或自己建立",
        "从社区数据库选择，或自己创建",
        "Pick one from a community database, or create your own",
    )
    val wifiTv = L("Wi-Fi 電視", "Wi-Fi 电视", "Wi-Fi TV")
    val wifiTvDetail = L(
        "Android TV 或 Google TV",
        "Android TV 或 Google TV",
        "Android TV or Google TV",
    )
    val noRemotes = L("還沒有遙控器", "还没有遥控器", "No remotes yet")
    val noRemotesText = L(
        "新增冷氣、音響、投影機或其他裝置的遙控器。",
        "添加空调、音响、投影仪或其他设备的遥控器。",
        "Add remotes for air conditioners, speakers, projectors and more.",
    )
    val noMacros = L("還沒有巨集", "还没有宏", "No macros yet")
    val noMacrosText = L(
        "巨集會依序發射多個按鍵，例如一次開啟電視和音響。",
        "宏会依次发射多个按键，例如一次打开电视和音响。",
        "A macro sends several keys in order, for example to turn on the TV and speakers.",
    )
    val newMacro = L("新增巨集", "新建宏", "New macro")
    val editMacro = L("編輯巨集", "编辑宏", "Edit macro")
    val addStep = L("新增步驟", "添加步骤", "Add step")
    val replaceStep = L("更換步驟", "更换步骤", "Replace step")
    val noStepsText = L("新增要依序發射的按鍵。", "添加要依次发射的按键。", "Add the keys to send, in order.")
    val stepCount = L("%s 個步驟", "%s 个步骤", "Steps: %s")
    val chooseRemote = L("選擇遙控器", "选择遥控器", "Choose a remote")
    val remoteDeleted = L("遙控器已刪除，仍可發射", "遥控器已删除，仍可发射", "Remote deleted, still works")

    // Remotes and layout
    val editLayout = L("編輯配置", "编辑布局", "Edit layout")
    val switchLayout = L("切換版面", "切换版面", "Switch layout")
    val specialLayout = L("使用專屬版面", "使用专属版面", "Use special layout")
    val arrangeAutomatically = L("自動排列按鍵", "自动排列按键", "Arrange keys automatically")
    val arrangeAutomaticallyDetail = L(
        "將常用按鍵放到習慣的位置",
        "将常用按键放到习惯的位置",
        "Puts common keys where you expect them",
    )
    val noKeys = L("還沒有按鍵", "还没有按键", "No keys yet")
    val noKeysText = L("新增按鍵並指定紅外線碼。", "添加按键并指定红外码。", "Add keys and give them infrared codes.")
    val addKey = L("新增按鍵", "添加按键", "Add key")
    val allKeysPlaced = L("所有按鍵都已放上版面。", "所有按键都已放上版面。", "All keys are on the layout.")
    val gridSize = L("格線大小", "网格大小", "Grid size")
    val gridSizeText = L(
        "放不下的按鍵會移到「其他按鍵」。",
        "放不下的按键会移到“其他按键”。",
        "Keys that no longer fit move to “Other keys”.",
    )
    val columns = L("%s 欄", "%s 列", "Columns: %s")
    val rows = L("%s 列", "%s 行", "Rows: %s")
    val byProtocol = L("協定", "协议", "Protocol")
    val rawSignal = L("原始訊號", "原始信号", "Raw signal")
    val protocol = L("協定", "协议", "Protocol")
    val device = L("裝置碼", "设备码", "Device")
    val subdevice = L("子裝置", "子设备", "Subdevice")
    val command = L("指令碼", "指令码", "Command")
    val codeNumberHint = L(
        "十進位，或以 0x 開頭的十六進位。",
        "十进制，或以 0x 开头的十六进制。",
        "Decimal, or hexadecimal with a leading 0x.",
    )
    val carrierFrequency = L("載波頻率（Hz）", "载波频率（Hz）", "Carrier frequency (Hz)")
    val durations = L("微秒長度或 Pronto 碼", "微秒长度或 Pronto 码", "Durations in µs, or a Pronto code")

    // Adding a remote
    val addIrRemote = L("新增紅外線遙控器", "添加红外遥控器", "Add infrared remote")
    val noDatabase = L("還沒有紅外線資料庫", "还没有红外数据库", "No infrared database yet")
    val noDatabaseText = L(
        "下載免費的社群資料庫，就能尋找你的裝置。",
        "下载免费的社区数据库，就能查找你的设备。",
        "Download a free community database to look up your device.",
    )
    val downloadDatabase = L("選擇資料庫", "选择数据库", "Choose a database")
    val createOwnRemote = L("自己建立遙控器", "自己创建遥控器", "Create your own remote")
    val createOwnRemoteDetail = L("自行輸入紅外線碼", "自行输入红外码", "Enter the infrared codes yourself")
    val createOwnRemoteText = L(
        "先為遙控器命名，接著就能新增按鍵。",
        "先为遥控器命名，接着就能添加按键。",
        "Name the remote first. Then you can add its keys.",
    )
    val searchTypes = L("搜尋裝置類型", "搜索设备类型", "Search device types")
    val searchBrands = L("搜尋品牌", "搜索品牌", "Search brands")
    val nothingFound = L("找不到結果", "找不到结果", "Nothing found")
    val noCodesText = L(
        "這個品牌沒有可用的紅外線碼。可試試其他資料庫。",
        "这个品牌没有可用的红外码。可试试其他数据库。",
        "This brand has no usable codes. Try another database.",
    )
    val cannotRead = L("無法讀取紅外線碼", "无法读取红外码", "Cannot read the codes")
    val tryKeys = L(
        "對準裝置試按幾個鍵。沒反應就換下一個。",
        "对准设备试按几个键。没反应就换下一个。",
        "Point at the device and try some keys. If nothing happens, go to the next one.",
    )
    val modelWithKeys = L("%s · %s 個按鍵", "%s · %s 个按键", "%s · keys: %s")
    val itWorks = L("有反應，儲存", "有反应，保存", "It works, save")
    val tvNameOptional = L("電視名稱（選填）", "电视名称（选填）", "TV name (optional)")
    val typeNameOptional = L("類型名稱（選填）", "类型名称（选填）", "Type name (optional)")
    val showNames = L("顯示名稱", "显示名称", "Show names")
    val showIcons = L("顯示圖示", "显示图标", "Show icons")
    val brandOptional = L("品牌（選填）", "品牌（选填）", "Brand (optional)")
    val modelOptional = L("型號（選填）", "型号（选填）", "Model (optional)")
    val deviceType = L("裝置類型", "设备类型", "Device type")
    val typeAirConditioner = L("冷氣", "空调", "AC")
    val typeAudio = L("音響", "音响", "Audio")
    val typeLight = L("燈具", "灯具", "Light")
    val typeFan = L("風扇", "风扇", "Fan")
    val typeProjector = L("投影機", "投影仪", "Projector")
    val typeCamera = L("相機", "相机", "Camera")
    val typeOther = L("其他", "其他", "Other")

    // Touchpad
    val showTouchpad = L("顯示觸控板", "显示触控板", "Show touchpad")
    val showKeys = L("顯示按鍵", "显示按键", "Show keys")
    val touchpadHint = L("滑動移動，輕觸確定", "滑动移动，轻触确定", "Swipe to move, tap for OK")
    val textForTv = L("要輸入的文字", "要输入的文字", "Text to type")

    // Settings
    val appearance = L("外觀", "外观", "Appearance")
    val devices = L("連線與裝置", "连接与设备", "Connected devices")
    val themeAndColors = L("主題與顏色", "主题与颜色", "Theme and colors")
    val language = L("語言", "语言", "Language")
    val refreshRate = L("畫面更新率", "屏幕刷新率", "Refresh rate")
    val wallpaperColors = L("使用桌布的顏色", "使用壁纸的颜色", "Use wallpaper colors")
    val ownColors = L("自訂顏色", "自定义颜色", "Your own colors")
    val colorBackground = L("背景", "背景", "Background")
    val colorKeys = L("按鍵", "按键", "Keys")
    val colorText = L("文字", "文字", "Text")
    val colorAccent = L("強調", "强调", "Accent")
    val editLight = L("編輯淺色", "编辑浅色", "Edit light")
    val editDark = L("編輯深色", "编辑深色", "Edit dark")
    val resetColors = L("恢復預設顏色", "恢复默认颜色", "Reset colors")
    val hue = L("色相", "色相", "Hue")
    val shade = L("飽和度與亮度", "饱和度与亮度", "Saturation and brightness")
    val hexCode = L("色碼", "色码", "Hex code")
    val keys = L("按鍵", "按键", "Keys")
    val vibrate = L("按鍵震動", "按键振动", "Vibrate on key press")
    val volumeKeysControlTv = L("手機音量鍵控制電視", "手机音量键控制电视", "Phone volume keys control the TV")
    val volumeKeysControlTvDetail = L("關閉後改為控制盒子", "关闭后改为控制盒子", "When off, they control the box")
    val volumeKeysInLibrary = L(
        "音量鍵也控制遙控器庫的 Wi-Fi 電視",
        "音量键也控制遥控器库的 Wi-Fi 电视",
        "Volume keys also control Wi-Fi TVs in the library",
    )
    val touchpadForTvs = L("Wi-Fi 電視預設使用觸控板", "Wi-Fi 电视默认使用触控板", "Use the touchpad for Wi-Fi TVs")
    val specialLayouts = L("相機與燈具專屬版面", "相机与灯具专属版面", "Special layouts for cameras and lights")
    val specialLayoutsDetail = L("只影響遙控器庫", "仅影响遥控器库", "Only affects the remote library")
    val textOnlyKeys = L(
        "遙控器庫的按鍵只顯示文字",
        "遥控器库的按键只显示文字",
        "Show text instead of icons in the library",
    )
    val irDatabases = L("紅外線資料庫", "红外数据库", "Infrared databases")
    val irDatabasesText = L(
        "從 GitHub 下載的社群資料。下載後不需網路即可使用。",
        "从 GitHub 下载的社区数据。下载后无需网络即可使用。",
        "Community data from GitHub. Works offline once downloaded.",
    )
    val downloading = L("下載中", "下载中", "Downloading")
    val downloadingPercent = L("下載中 %s%", "下载中 %s%", "Downloading %s%")
    val downloadingDatabase = L("正在下載紅外線資料庫", "正在下载红外数据库", "Downloading infrared database")
    val extracting = L("解壓縮中", "解压中", "Extracting")
    val installed = L("已安裝", "已安装", "Installed")
    val downloadFailed = L("下載失敗：%s", "下载失败：%s", "Download failed: %s")
    val deleteDatabaseText = L(
        "已儲存的遙控器不受影響。",
        "已保存的遥控器不受影响。",
        "Remotes you saved are not affected.",
    )
    val showLog = L("顯示記錄", "显示日志", "Show log")
    val security = L("隱私與安全", "隐私与安全", "Privacy and security")
    val privacy = L("隱私權", "隐私", "Privacy")
    val privacyDetail = L("資料只留在這支手機", "数据只留在这部手机", "Your data stays on this phone")
    val forgetPairings = L("忘記所有配對", "忘记所有配对", "Forget all pairings")
    val forgetPairingsDetail = L(
        "刪除這支手機的配對金鑰",
        "删除这部手机的配对密钥",
        "Deletes the pairing key of this phone",
    )
    val forgetPairingsText = L(
        "之後每台電視和盒子都要重新輸入配對碼。",
        "之后每台电视和盒子都要重新输入配对码。",
        "You will need to pair every TV and box again.",
    )
    val forget = L("忘記", "忘记", "Forget")
    val pairingsForgotten = L("已刪除所有配對", "已删除所有配对", "All pairings deleted")
    val checkForUpdates = L("檢查更新", "检查更新", "Check for updates")
    val checkForUpdatesDetail = L(
        "向 GitHub 查詢最新版本",
        "向 GitHub 查询最新版本",
        "Asks GitHub for the latest version",
    )
    val upToDate = L("已是最新版本", "已是最新版本", "You have the latest version")
    val updateCheckFailed = L(
        "無法檢查更新，請稍後再試",
        "无法检查更新，请稍后再试",
        "Could not check for updates. Try again later.",
    )
    val updateAvailable = L(
        "有新版本 %s，點一下開啟下載頁",
        "有新版本 %s，点一下打开下载页",
        "Version %s is available. Tap to open the download page.",
    )
    val stable = L("穩定版", "稳定版", "Stable")
    val beta = L("測試版", "测试版", "Beta")
    val credits = L("授權與致謝", "许可与致谢", "License and credits")
    val version = L("版本 %s", "版本 %s", "Version %s")

    val privacyText = L(
        "Anti-Remote 不收集任何資料，沒有廣告，也沒有追蹤。\n\n" +
            "裝置位址、配對金鑰、捷徑和帳號備註只存在這支手機，也不會納入備份。\n\n" +
            "指令只在你的區域網路內傳送，或以紅外線發射。只有在你下載資料庫、檢查更新或開啟登入頁時，" +
            "才會連上網際網路。",
        "Anti-Remote 不收集任何数据，没有广告，也没有跟踪。\n\n" +
            "设备地址、配对密钥、快捷方式和账号备注只存在这部手机，也不会纳入备份。\n\n" +
            "指令只在你的局域网内传送，或以红外发射。只有在你下载数据库、检查更新或打开登录页时，" +
            "才会连上互联网。",
        "Anti-Remote collects no data and has no ads or tracking.\n\n" +
            "Device addresses, pairing keys, shortcuts and account notes are stored only on this " +
            "phone and are left out of backups.\n\n" +
            "Commands stay on your local network or are sent by infrared. The app goes online " +
            "only when you download a database, check for updates or open a sign-in page.",
    )
    val creditsText = L(
        "依 GNU GPL-3.0 授權。\n\n" +
            "wen：整合遙控介面，以及 Panasonic 紅外線碼、中文輸入與語音輸入的修正。\n" +
            "monuk7735：上游專案 Nope Remote，提供 Android TV 與紅外線的基礎。\n\n" +
            "紅外線碼來自 probonopd/irdb、irext、ysard/mi_remote_database、Lucaslhm/Flipper-IRDB " +
            "與 flipperdevices/IRDB。",
        "依 GNU GPL-3.0 许可。\n\n" +
            "wen：整合遥控界面，以及 Panasonic 红外码、中文输入与语音输入的修正。\n" +
            "monuk7735：上游项目 Nope Remote，提供 Android TV 与红外的基础。\n\n" +
            "红外码来自 probonopd/irdb、irext、ysard/mi_remote_database、Lucaslhm/Flipper-IRDB " +
            "与 flipperdevices/IRDB。",
        "Licensed under the GNU GPL-3.0.\n\n" +
            "wen: the combined remote, and fixes for Panasonic codes, Chinese and voice input.\n" +
            "monuk7735: Nope Remote, the basis for Android TV and infrared.\n\n" +
            "Infrared codes come from probonopd/irdb, irext, ysard/mi_remote_database, " +
            "Lucaslhm/Flipper-IRDB and flipperdevices/IRDB.",
    )

    private val errorInvalidAddress = L(
        "這個 IP 位址無效",
        "这个 IP 地址无效",
        "This address is not valid",
    )
    private val errorNotFound = L(
        "找不到裝置，請確認已開機並連上同一個 Wi-Fi",
        "找不到设备，请确认已开机并连上同一个 Wi-Fi",
        "Device not found. Is it on and using the same Wi-Fi?",
    )
    private val errorRefused = L(
        "裝置拒絕連線，請確認它支援 Android TV 遙控",
        "设备拒绝连接，请确认它支持 Android TV 遥控",
        "The device refused. Does it support the Android TV remote?",
    )
    private val errorLost = L("連線中斷", "连接中断", "The connection was lost")
    private val errorIdentity = L(
        "這個位址上的裝置已不同，請重新配對",
        "这个地址上的设备已不同，请重新配对",
        "A different device answers here. Pair again to trust it.",
    )

    fun connectionError(reason: ErrorReason): L = when (reason) {
        ErrorReason.INVALID_ADDRESS -> errorInvalidAddress
        ErrorReason.NOT_FOUND -> errorNotFound
        ErrorReason.REFUSED -> errorRefused
        ErrorReason.FAILED -> offline
        ErrorReason.LOST -> errorLost
        ErrorReason.IDENTITY_CHANGED -> errorIdentity
    }

    /** Every text a connection problem can lead to. */
    val connectionErrors: List<L> = ErrorReason.entries.map(::connectionError)

    /** Reconnecting cannot solve this one, only pairing again can. */
    fun isIdentityError(reason: ErrorReason): Boolean = reason == ErrorReason.IDENTITY_CHANGED
}
