from __future__ import annotations
import os, hmac
from collections import defaultdict, deque
from typing import Any
from fastapi import FastAPI, Header, HTTPException
from pydantic import BaseModel, Field
from .engine import analyze

app=FastAPI(title="AURORA Trading Analyzer API",version="1.0.0")
KEY=os.getenv("AURORA_BRIDGE_KEY","")
STORE: dict[str,deque]=defaultdict(lambda:deque(maxlen=500))

class Candle(BaseModel):
    symbol:str=Field(min_length=1,max_length=40)
    timeframe:str=Field(default="M1",max_length=8)
    epoch:int
    open:float; high:float; low:float; close:float
    source:str=Field(default="MT5",max_length=12)

@app.get("/health")
def health(): return {"ok":True,"service":"aurora-api"}

@app.post("/mt5/candle")
def mt5_candle(c:Candle, x_aurora_key:str=Header(default="")):
    if not KEY: raise HTTPException(503,"Server bridge key belum dikonfigurasi.")
    if not hmac.compare_digest(x_aurora_key,KEY): raise HTTPException(401,"Bridge key tidak valid.")
    if c.high < max(c.open,c.close,c.low) or c.low > min(c.open,c.close,c.high):
        raise HTTPException(422,"OHLC tidak valid.")
    key=f"{c.source}:{c.symbol}:{c.timeframe}"
    row=c.model_dump()
    q=STORE[key]
    if q and q[-1]["epoch"]==c.epoch: q[-1]=row
    elif not q or c.epoch>q[-1]["epoch"]: q.append(row)
    return {"accepted":True,"stored":len(q),"key":key}

@app.get("/candles/{source}/{symbol}/{timeframe}")
def candles(source:str,symbol:str,timeframe:str):
    key=f"{source}:{symbol}:{timeframe}"
    return {"candles":list(STORE[key])}

@app.get("/signals/{source}/{symbol}/{timeframe}")
def signals(source:str,symbol:str,timeframe:str):
    key=f"{source}:{symbol}:{timeframe}"
    data=list(STORE[key])
    return analyze(data)

@app.get("/risk")
def risk(balance:float, risk_percent:float, stop_loss_points:float, point_value_per_lot:float=1.0):
    if balance<=0 or not 0<risk_percent<=2 or stop_loss_points<=0 or point_value_per_lot<=0:
        raise HTTPException(422,"Parameter risiko tidak valid. Risiko harus >0 dan maksimal 2%.")
    risk_cash=balance*risk_percent/100
    lots=risk_cash/(stop_loss_points*point_value_per_lot)
    return {"risk_amount":risk_cash,"estimated_lot":lots,"note":"Sesuaikan point value, contract size, dan lot minimum dengan spesifikasi broker."}
