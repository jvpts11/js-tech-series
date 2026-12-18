.asm 3
.arch jsc:x86
.start Corpus.ReachCorpus console

.class Corpus.ReachCorpus

.method static void Main() slots 9
    ldstr   "door"
    ldnull
    ldfn    Corpus.ReachCorpus.Heard(ChannelMessage) -> void
    call    Channel.Listen(string, Action<ChannelMessage>) -> void
    ldstr   "door"
    ldstr   "open"
    call    Channel.Send(string, object) -> void
    ldstr   "door"
    call    Channel.Close(string) -> void
    ldc.i4  7000
    ldnull
    ldfn    Corpus.ReachCorpus.Taken(Connection) -> void
    call    Port.Listen(int, Action<Connection>) -> void
    ldc.i4  5000
    ldnull
    ldfn    Corpus.ReachCorpus.Arrived(Datagram) -> void
    call    Port.Bind(int, Action<Datagram>) -> void
    ldstr   "srv-web"
    ldc.i4  7000
    ldnull
    ldfn    Corpus.ReachCorpus.Opened(Connection) -> void
    call    Port.Connect(string, int, Action<Connection>) -> void
    ldstr   "srv-web"
    ldc.i4  5000
    ldstr   "ping"
    call    Port.SendTo(string, int, object) -> void
    ldc.i4  7000
    call    Port.Close(int) -> void
    ldc.i4  8080
    call    Http.Serve(int) -> HttpServer
    stloc   0
    ldloc   0
    ldstr   "/items/{id}"
    ldnull
    ldfn    Corpus.ReachCorpus.Item(HttpRequest) -> void
    call    HttpServer.Get(string, Action<HttpRequest>) -> void
    ldloc   0
    ldstr   "/items"
    ldnull
    ldfn    Corpus.ReachCorpus.Item(HttpRequest) -> void
    call    HttpServer.Post(string, Action<HttpRequest>) -> void
    ldloc   0
    ldstr   "/items/{id}"
    ldnull
    ldfn    Corpus.ReachCorpus.Item(HttpRequest) -> void
    call    HttpServer.Put(string, Action<HttpRequest>) -> void
    ldloc   0
    ldstr   "/items/{id}"
    ldnull
    ldfn    Corpus.ReachCorpus.Item(HttpRequest) -> void
    call    HttpServer.Patch(string, Action<HttpRequest>) -> void
    ldloc   0
    ldstr   "/items/{id}"
    ldnull
    ldfn    Corpus.ReachCorpus.Item(HttpRequest) -> void
    call    HttpServer.Delete(string, Action<HttpRequest>) -> void
    ldloc   0
    ldstr   "/items"
    ldnull
    ldfn    Corpus.ReachCorpus.Item(HttpRequest) -> void
    call    HttpServer.Head(string, Action<HttpRequest>) -> void
    ldloc   0
    ldstr   "/items"
    ldnull
    ldfn    Corpus.ReachCorpus.Item(HttpRequest) -> void
    call    HttpServer.Options(string, Action<HttpRequest>) -> void
    ldloc   0
    ldstr   "GET"
    ldstr   "/"
    ldnull
    ldfn    Corpus.ReachCorpus.Item(HttpRequest) -> void
    call    HttpServer.Route(string, string, Action<HttpRequest>) -> void
    ldstr   ""
    ldloc   0
    ldfld   HttpServer.Port
    call    string.Concat(string, int) -> string
    ldloc   0
    ldfld   HttpServer.Secure
    call    string.Concat(string, bool) -> string
    call    Console.PrintLine(string) -> void
    ldloc   0
    call    HttpServer.Stop() -> void
    ldc.i4  8443
    call    Http.ServeSecure(int) -> HttpServer
    stloc   1
    ldloc   1
    call    HttpServer.Stop() -> void
    ldstr   "http://srv-web/items/1"
    call    Http.Get(string) -> HttpResponse
    call    Corpus.ReachCorpus.Show(HttpResponse) -> void
    ldstr   "http://srv-web/items"
    ldstr   "{}"
    call    Http.Post(string, string) -> HttpResponse
    call    Corpus.ReachCorpus.Show(HttpResponse) -> void
    ldstr   "http://srv-web/items/1"
    ldstr   "{}"
    call    Http.Put(string, string) -> HttpResponse
    call    Corpus.ReachCorpus.Show(HttpResponse) -> void
    ldstr   "http://srv-web/items/1"
    ldstr   "{}"
    call    Http.Patch(string, string) -> HttpResponse
    call    Corpus.ReachCorpus.Show(HttpResponse) -> void
    ldstr   "http://srv-web/items/1"
    call    Http.Delete(string) -> HttpResponse
    call    Corpus.ReachCorpus.Show(HttpResponse) -> void
    ldstr   "http://srv-web/items"
    call    Http.Head(string) -> HttpResponse
    call    Corpus.ReachCorpus.Show(HttpResponse) -> void
    ldstr   "http://srv-web/items"
    call    Http.Options(string) -> HttpResponse
    call    Corpus.ReachCorpus.Show(HttpResponse) -> void
    newobj  List<string>()
    stloc   2
    ldloc   2
    ldstr   "Accept: application/json"
    call    List.Add(string) -> void
    ldstr   "GET"
    ldstr   "https://srv-web/items"
    ldstr   ""
    ldloc   2
    ldc.i4  1
    call    Http.Send(string, string, string, List<string>, bool) -> HttpResponse
    call    Corpus.ReachCorpus.Show(HttpResponse) -> void
    ldloc   2
    call    Json.Stringify(object) -> string
    call    Console.PrintLine(string) -> void
    ldstr   "info"
    ldstr   "The corpus ran"
    call    EventLog.Write(string, string) -> void
    ldsfld  Navigation.Aboard
    brfalse L2
    ldsfld  Navigation.Piloted
    ldc.i4  0
    ceq
    br      L3
L2: ldc.i4  0
L3: brfalse L1
    ldstr   ""
    ldsfld  Navigation.X
    call    string.Concat(string, double) -> string
    ldsfld  Navigation.Z
    call    string.Concat(string, double) -> string
    ldsfld  Navigation.Altitude
    call    string.Concat(string, double) -> string
    ldsfld  Navigation.Pressure
    call    string.Concat(string, double) -> string
    ldsfld  Navigation.Speed
    call    string.Concat(string, double) -> string
    ldsfld  Navigation.Climb
    call    string.Concat(string, double) -> string
    ldsfld  Navigation.Pitch
    call    string.Concat(string, double) -> string
    ldsfld  Navigation.Roll
    call    string.Concat(string, double) -> string
    ldsfld  Navigation.Heading
    call    string.Concat(string, double) -> string
    ldsfld  Navigation.AboveGround
    call    string.Concat(string, double) -> string
    ldsfld  Navigation.ClearAhead
    call    string.Concat(string, double) -> string
    call    Console.PrintLine(string) -> void
    newobj  List<double>()
    stloc   3
    ldloc   3
    ldc.i4  0
    conv.r8
    call    List.Add(double) -> void
    ldloc   3
    ldc.i4  90
    conv.r8
    call    List.Add(double) -> void
    ldloc   3
    ldc.i4  0
    conv.r8
    call    List.Add(double) -> void
    ldloc   3
    ldc.i4  4
    conv.r8
    ldc.i4  0
    call    Navigation.FollowRoute(List<double>, double, bool) -> bool
    pop
    ldc.i4  10
    conv.r8
    ldc.i4  90
    conv.r8
    ldc.i4  10
    conv.r8
    ldc.i4  4
    conv.r8
    call    Navigation.GoTo(double, double, double, double) -> bool
    pop
    ldc.i4  100
    conv.r8
    ldc.i4  2
    conv.r8
    call    Navigation.HoldAltitude(double, double) -> bool
    pop
    ldc.i4  20
    conv.r8
    ldc.i4  64
    conv.r8
    ldc.i4  20
    conv.r8
    ldc.i4  1
    conv.r8
    call    Navigation.Dock(double, double, double, double) -> bool
    pop
    call    Navigation.Release() -> bool
    pop
L1: ldstr   "Wallets/main.wallet"
    call    Wallet.Address(string) -> string
    stloc   4
    ldloc   4
    ldstr   ""
    ceq
    ldc.i4  0
    ceq
    brfalse L5
    ldloc   4
    call    Wallet.Balance(string) -> long
    ldc.i4  100000000
    conv.i8
    cgt
    br      L6
L5: ldc.i4  0
L6: brfalse L4
    ldstr   "Wallets/main.wallet"
    ldloc   4
    ldc.i4  100000000
    conv.i8
    ldstr   "Back to myself"
    call    Wallet.Send(string, string, long, string) -> bool
    pop
L4: ldstr   ""
    ldsfld  Chain.Height
    call    string.Concat(string, int) -> string
    ldsfld  Chain.Difficulty
    call    string.Concat(string, long) -> string
    ldsfld  Chain.Reward
    call    string.Concat(string, long) -> string
    call    Console.PrintLine(string) -> void
    ldsfld  Miner.Installed
    brfalse L8
    ldsfld  Miner.Status
    ldsfld  Miner.Hashrate
    call    string.Concat(string, long) -> string
    ldsfld  Miner.Pool
    call    string.Concat(string, string) -> string
    ldsfld  Miner.Address
    call    string.Concat(string, string) -> string
    ldsfld  Miner.Background
    call    string.Concat(string, bool) -> string
    call    Console.PrintLine(string) -> void
    ldloc   4
    call    Miner.SetAddress(string) -> void
    ldstr   ""
    call    Miner.UsePool(string) -> void
    call    Miner.MineAlone() -> void
    call    Miner.Start() -> bool
    brfalse L8
    call    Miner.Stop() -> void
L8: call    Pool.Names() -> List<string>
    stloc   5
    ldc.i4  0
    stloc   6
L9: ldloc   6
    ldloc   5
    ldfld   List.Count
    bge     L11
    ldloc   5
    ldloc   6
    call    List.Get(int) -> string
    stloc   7
    ldloc   7
    call    Pool.Of(string) -> Pool
    stloc   8
    ldloc   8
    ldfld   Pool.Name
    ldloc   8
    ldfld   Pool.Host
    call    string.Concat(string, string) -> string
    ldloc   8
    ldfld   Pool.FeePermille
    call    string.Concat(string, int) -> string
    ldloc   8
    ldfld   Pool.Hashrate
    call    string.Concat(string, long) -> string
    ldloc   8
    ldfld   Pool.Members
    call    string.Concat(string, int) -> string
    ldloc   8
    ldfld   Pool.Found
    call    string.Concat(string, int) -> string
    call    Console.PrintLine(string) -> void
L10: ldloc   6
    ldc.i4  1
    add
    stloc   6
    br      L9
L11: ret

.method static void Heard(ChannelMessage) slots 1
    ldloc   0
    ldfld   ChannelMessage.Channel
    ldloc   0
    ldfld   ChannelMessage.From
    call    string.Concat(string, string) -> string
    ldloc   0
    ldfld   ChannelMessage.Value
    call    string.Concat(string, object) -> string
    ldloc   0
    ldfld   ChannelMessage.Tick
    call    string.Concat(string, long) -> string
    call    Console.PrintLine(string) -> void
    ret

.method static void Taken(Connection) slots 1
    ldloc   0
    ldfld   Connection.Remote
    ldloc   0
    ldfld   Connection.RemotePort
    call    string.Concat(string, int) -> string
    ldloc   0
    ldfld   Connection.LocalPort
    call    string.Concat(string, int) -> string
    call    Console.PrintLine(string) -> void
    ldloc   0
    ldnull
    ldfn    Corpus.ReachCorpus.Echoed(PortMessage) -> void
    call    Connection.OnReceive(Action<PortMessage>) -> void
    ldloc   0
    ldnull
    ldfn    Corpus.ReachCorpus.Ended(Connection) -> void
    call    Connection.OnClose(Action<Connection>) -> void
    ret

.method static void Opened(Connection) slots 1
    ldloc   0
    ldfld   Connection.Open
    ldc.i4  0
    ceq
    brfalse L1
    ldloc   0
    ldfld   Connection.Error
    call    Console.PrintLine(string) -> void
    ret
L1: ldloc   0
    ldstr   "hello"
    call    Connection.Send(object) -> void
    ret

.method static void Echoed(PortMessage) slots 1
    ldloc   0
    ldfld   PortMessage.Connection
    ldstr   "echo "
    ldloc   0
    ldfld   PortMessage.Value
    call    string.Concat(string, object) -> string
    ldloc   0
    ldfld   PortMessage.Tick
    call    string.Concat(string, long) -> string
    call    Connection.Send(object) -> void
    ret

.method static void Ended(Connection) slots 1
    ldloc   0
    call    Connection.Close() -> void
    ret

.method static void Arrived(Datagram) slots 1
    ldloc   0
    ldfld   Datagram.From
    ldloc   0
    ldfld   Datagram.FromPort
    call    string.Concat(string, int) -> string
    ldloc   0
    ldfld   Datagram.Port
    call    string.Concat(string, int) -> string
    ldloc   0
    ldfld   Datagram.Value
    call    string.Concat(string, object) -> string
    ldloc   0
    ldfld   Datagram.Tick
    call    string.Concat(string, long) -> string
    call    Console.PrintLine(string) -> void
    ret

.method static void Item(HttpRequest) slots 1
    ldloc   0
    ldfld   HttpRequest.Method
    ldloc   0
    ldfld   HttpRequest.Path
    call    string.Concat(string, string) -> string
    ldloc   0
    ldfld   HttpRequest.Query
    call    string.Concat(string, string) -> string
    ldloc   0
    ldfld   HttpRequest.Body
    call    string.Concat(string, string) -> string
    ldloc   0
    ldfld   HttpRequest.Remote
    call    string.Concat(string, string) -> string
    ldloc   0
    ldfld   HttpRequest.Headers
    ldfld   List.Count
    call    string.Concat(string, int) -> string
    ldloc   0
    ldstr   "id"
    call    HttpRequest.Param(string) -> string
    call    string.Concat(string, string) -> string
    ldloc   0
    ldstr   "q"
    call    HttpRequest.QueryValue(string) -> string
    call    string.Concat(string, string) -> string
    ldloc   0
    ldstr   "Accept"
    call    HttpRequest.HeaderValue(string) -> string
    call    string.Concat(string, string) -> string
    call    Console.PrintLine(string) -> void
    ldloc   0
    ldstr   "Content-Type"
    ldstr   "application/json"
    call    HttpRequest.SetHeader(string, string) -> void
    ldloc   0
    ldc.i4  200
    ldstr   "{}"
    call    HttpRequest.Respond(int, string) -> void
    ret

.method static void Show(HttpResponse) slots 1
    ldstr   ""
    ldloc   0
    ldfld   HttpResponse.Status
    call    string.Concat(string, int) -> string
    ldloc   0
    ldfld   HttpResponse.Body
    call    string.Concat(string, string) -> string
    ldloc   0
    ldfld   HttpResponse.Headers
    ldfld   List.Count
    call    string.Concat(string, int) -> string
    ldloc   0
    ldfld   HttpResponse.Ok
    call    string.Concat(string, bool) -> string
    ldloc   0
    ldfld   HttpResponse.Error
    call    string.Concat(string, string) -> string
    ldloc   0
    ldstr   "Content-Type"
    call    HttpResponse.HeaderValue(string) -> string
    call    string.Concat(string, string) -> string
    call    Console.PrintLine(string) -> void
    ret
