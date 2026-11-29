// AURORA MT5 Bridge — sends CLOSED candles only; contains no trading/order functions.
#property strict
#property version "1.00"
input string BackendUrl = "https://YOUR_HTTPS_BACKEND/mt5/candle";
input string BridgeKey = "CHANGE_THIS_SECRET";
input ENUM_TIMEFRAMES Timeframe = PERIOD_M1;
input int TimerSeconds = 5;
datetime lastSent = 0;

int OnInit(){ EventSetTimer(MathMax(1,TimerSeconds)); return(INIT_SUCCEEDED); }
void OnDeinit(const int reason){ EventKillTimer(); }
void OnTimer(){
   MqlRates rates[2];
   if(CopyRates(_Symbol,Timeframe,0,2,rates)!=2) return;
   MqlRates bar=rates[1]; // last completed candle
   if(bar.time<=lastSent) return;
   string tf=EnumToString(Timeframe);
   string body=StringFormat("{\"symbol\":\"%s\",\"timeframe\":\"%s\",\"epoch\":%I64d,\"open\":%.10f,\"high\":%.10f,\"low\":%.10f,\"close\":%.10f,\"source\":\"MT5\"}",
      _Symbol,tf,(long)bar.time,bar.open,bar.high,bar.low,bar.close);
   char data[],result[]; string headers="Content-Type: application/json\r\nX-Aurora-Key: "+BridgeKey+"\r\n";
   StringToCharArray(body,data,0,WHOLE_ARRAY,CP_UTF8);
   ArrayResize(data,ArraySize(data)-1);
   string response_headers;
   int code=WebRequest("POST",BackendUrl,headers,8000,data,result,response_headers);
   if(code>=200 && code<300) lastSent=bar.time;
   else Print("AURORA bridge error HTTP=",code," lastError=",GetLastError()," response=",CharArrayToString(result));
}
