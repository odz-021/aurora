"""Deterministic, educational signal engine. Never places trades."""
from __future__ import annotations
from typing import Any

def _ema(values: list[float], period: int) -> float | None:
    if len(values) < period: return None
    k=2/(period+1); value=sum(values[:period])/period
    for price in values[period:]: value=price*k+value*(1-k)
    return value

def _rsi(values: list[float], period: int=14) -> float | None:
    if len(values) <= period: return None
    gains=[]; losses=[]
    for i in range(len(values)-period, len(values)):
        d=values[i]-values[i-1]; gains.append(max(d,0)); losses.append(max(-d,0))
    avg_gain=sum(gains)/period; avg_loss=sum(losses)/period
    if avg_loss == 0: return 100.0
    return 100-(100/(1+avg_gain/avg_loss))

def _atr(candles: list[dict[str,Any]], period: int=14) -> float | None:
    if len(candles) <= period: return None
    tr=[]
    for i in range(1,len(candles)):
        c,p=candles[i],candles[i-1]
        tr.append(max(c["high"]-c["low"],abs(c["high"]-p["close"]),abs(c["low"]-p["close"])))
    return sum(tr[-period:])/period

def analyze(candles: list[dict[str,Any]]) -> dict[str,Any]:
    if len(candles)<55:
        return {"signal":"WAIT","reason":"Minimal 55 candle tertutup diperlukan.","bars":len(candles)}
    c=candles[-100:]; closes=[x["close"] for x in c]
    e20,e50,r,a=_ema(closes,20),_ema(closes,50),_rsi(closes),_atr(c)
    last,prev=c[-1],c[-2]
    # Swing break proxy: last close breaks the prior 10-bar range.
    prior=c[-11:-1]
    bos_up=last["close"]>max(x["high"] for x in prior)
    bos_down=last["close"]<min(x["low"] for x in prior)
    # Liquidity sweep proxy: wick beyond prior 10-bar extreme then close back inside.
    sweep_low=last["low"]<min(x["low"] for x in prior) and last["close"]>min(x["low"] for x in prior)
    sweep_high=last["high"]>max(x["high"] for x in prior) and last["close"]<max(x["high"] for x in prior)
    bullish=last["close"]>last["open"] and last["close"]>prev["close"]
    bearish=last["close"]<last["open"] and last["close"]<prev["close"]
    signal="WAIT"; reason="Konfirmasi tren, momentum, dan struktur belum lengkap."
    if e20 and e50 and r is not None:
        if e20>e50 and 52<=r<=68 and bullish and (bos_up or sweep_low):
            signal="BUY"; reason="Bias EMA naik, RSI mendukung, candle bullish dan konfirmasi struktur/sweep terdeteksi."
        elif e20<e50 and 32<=r<=48 and bearish and (bos_down or sweep_high):
            signal="SELL"; reason="Bias EMA turun, RSI mendukung, candle bearish dan konfirmasi struktur/sweep terdeteksi."
    return {"signal":signal,"reason":reason,"bars":len(candles),"price":last["close"],
            "ema20":e20,"ema50":e50,"rsi14":r,"atr14":a,
            "structure":{"bos_up":bos_up,"bos_down":bos_down,"sweep_low":sweep_low,"sweep_high":sweep_high},
            "timeframe":"source timeframe"}
