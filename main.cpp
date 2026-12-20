#include <SDL.h>
#include <cmath>
#include <cstdio>
#include <cstdlib>
#include <algorithm>

struct Target {
    float x, y, z;
};

Target targets[6];

int width = 1280;
int height = 720;

float cameraX = 0;
float aimX = 640;
float aimY = 360;

int score = 0;
int ammo = 30;

Uint32 flashTime = 0;
Uint32 reloadTime = 0;

SDL_Window* window = nullptr;
SDL_Renderer* renderer = nullptr;

void color(int r, int g, int b)
{
    SDL_SetRenderDrawColor(renderer,r,g,b,255);
}

void rect(int x,int y,int w,int h)
{
    SDL_Rect r = {x,y,w,h};
    SDL_RenderFillRect(renderer,&r);
}

void line(int x1,int y1,int x2,int y2)
{
    SDL_RenderDrawLine(renderer,x1,y1,x2,y2);
}

void spawn(int i)
{
    targets[i].x = (rand()%140-70)/10.0f;
    targets[i].y = 1.2f;
    targets[i].z = 6.0f + rand()%13;
}

int projectX(float x,float z)
{
    return int(width*0.5f+
        (x-cameraX)*height*0.85f/z);
}

int projectY(float y,float z)
{
    return int(height*0.5f+
        (1.65f-y)*height*0.85f/z);
}

void shoot()
{
    if(ammo<=0 || reloadTime!=0)
        return;

    ammo--;
    flashTime = SDL_GetTicks()+70;

    int hit=-1;
    float nearest=1000;

    for(int i=0;i<6;i++)
    {
        Target t=targets[i];

        int x=projectX(t.x,t.z);
        int y=projectY(t.y,t.z);
        int s=int(height*0.55f/t.z);

        if(std::abs(aimX-x)<s &&
           std::abs(aimY-y)<s &&
           t.z<nearest)
        {
            hit=i;
            nearest=t.z;
        }
    }

    if(hit>=0)
    {
        score++;
        spawn(hit);
    }

    if(ammo==0)
        reloadTime=SDL_GetTicks()+1600;
}

void drawRange()
{
    color(100,155,194);
    SDL_RenderClear(renderer);

    color(58,64,67);
    rect(0,height/2,width,height/2);

    int wallTop=projectY(5.0f,24);
    int wallBottom=projectY(0,24);

    color(113,112,103);
    rect(0,wallTop,width,wallBottom-wallTop);

    color(76,76,72);

    for(int i=-20;i<=20;i+=2)
    {
        int x=projectX(float(i),24);
        line(x,wallTop,x,wallBottom);
    }

    color(88,95,98);

    for(int i=-20;i<=20;i++)
    {
        line(projectX(float(i),2),
             projectY(0,2),
             projectX(float(i),24),
             projectY(0,24));
    }

    for(int z=2;z<=24;z+=2)
    {
        int y=projectY(0,float(z));
        line(0,y,width,y);
    }

    int order[6]={0,1,2,3,4,5};

    std::sort(order,order+6,
        [](int a,int b)
        {
            return targets[a].z>targets[b].z;
        });

    for(int j=0;j<6;j++)
    {
        Target t=targets[order[j]];

        int x=projectX(t.x,t.z);
        int y=projectY(t.y,t.z);
        int s=int(height*0.55f/t.z);

        color(35,35,38);
        rect(x-s/8,y,s/4,projectY(0,t.z)-y);

        color(220,215,190);
        rect(x-s,y-s,s*2,s*2);

        color(175,42,36);
        rect(x-s*2/3,y-s*2/3,s*4/3,s*4/3);

        color(245,205,75);
        rect(x-s/4,y-s/4,s/2,s/2);
    }
}

void drawWeapon()
{
    int x=int(width*0.68f);
    int y=int(height*0.76f);

    int recoil=SDL_GetTicks()<flashTime ? 12:0;

    y-=recoil;

    color(30,33,37);
    rect(x,y,width/6,height/8);

    color(48,52,58);
    rect(x+width/12,y+height/16,
         width/5,height/5);

    color(18,20,24);
    rect(x+width/11,y+height/10,
         width/22,height/7);

    color(93,65,42);
    rect(x-width/18,y+height/35,
         width/12,height/16);

    color(26,28,30);
    rect(x-width/9,y,width/9,height/35);

    if(SDL_GetTicks()<flashTime)
    {
        color(255,190,30);
        rect(x-width/9-18,y-10,22,25);

        color(255,245,150);
        rect(x-width/9-8,y-4,10,14);
    }
}

void drawHUD()
{
    int x=int(aimX);
    int y=int(aimY);

    color(50,255,110);

    line(x-14,y,x-5,y);
    line(x+5,y,x+14,y);
    line(x,y-14,x,y-5);
    line(x,y+5,x,y+14);

    color(20,25,30);
    rect(20,height-48,194,27);

    color(230,195,65);

    for(int i=0;i<ammo;i++)
        rect(25+i*6,height-43,4,17);

    color(65,230,120);

    for(int i=0;i<std::min(score,30);i++)
        rect(20+i*9,20,6,18);

    if(reloadTime)
    {
        color(255,185,40);
        rect(width/2-65,height/2+50,130,8);
    }
}

int main(int argc,char* argv[])
{
    SDL_SetHint(SDL_HINT_ORIENTATIONS,
                "LandscapeLeft LandscapeRight");

    SDL_SetHint(SDL_HINT_TOUCH_MOUSE_EVENTS,"0");

    if(SDL_Init(SDL_INIT_VIDEO|SDL_INIT_TIMER)!=0)
        return 1;

    Uint32 flags=SDL_WINDOW_SHOWN;

#ifdef __ANDROID__
    flags|=SDL_WINDOW_FULLSCREEN_DESKTOP;
#else
    flags|=SDL_WINDOW_RESIZABLE;
#endif

    window=SDL_CreateWindow(
        "Strike Zone",
        SDL_WINDOWPOS_CENTERED,
        SDL_WINDOWPOS_CENTERED,
        width,height,flags);

    if(!window)
        return 2;

    renderer=SDL_CreateRenderer(
        window,-1,SDL_RENDERER_ACCELERATED);

    if(!renderer)
        renderer=SDL_CreateRenderer(window,-1,0);

    if(!renderer)
        return 3;

    SDL_GetRendererOutputSize(
        renderer,&width,&height);

    aimX=width/2;
    aimY=height/2;

    for(int i=0;i<6;i++)
        spawn(i);

    bool running=true;
    int frames=0;

    Uint32 lastFPS=SDL_GetTicks();
    Uint32 previous=SDL_GetTicks();

    while(running)
    {
        Uint64 start=SDL_GetPerformanceCounter();

        Uint32 now=SDL_GetTicks();

        float dt=std::min(
            (now-previous)/1000.0f,0.05f);

        previous=now;

        SDL_Event e;

        while(SDL_PollEvent(&e))
        {
            if(e.type==SDL_QUIT)
                running=false;

            if(e.type==SDL_WINDOWEVENT)
                SDL_GetRendererOutputSize(
                    renderer,&width,&height);

            if(e.type==SDL_MOUSEMOTION)
            {
                aimX=float(e.motion.x);
                aimY=float(e.motion.y);
            }

            if(e.type==SDL_MOUSEBUTTONDOWN)
            {
                aimX=float(e.button.x);
                aimY=float(e.button.y);
                shoot();
            }

            if(e.type==SDL_FINGERDOWN)
            {
                aimX=e.tfinger.x*width;
                aimY=e.tfinger.y*height;
                shoot();
            }

            if(e.type==SDL_KEYDOWN)
            {
                if(e.key.keysym.sym==SDLK_ESCAPE)
                    running=false;

                if(e.key.keysym.sym==SDLK_r &&
                   reloadTime==0 && ammo<30)
                    reloadTime=SDL_GetTicks()+1600;
            }
        }

        const Uint8* keys=SDL_GetKeyboardState(nullptr);

        if(keys[SDL_SCANCODE_A])
            cameraX-=dt*4;

        if(keys[SDL_SCANCODE_D])
            cameraX+=dt*4;

        cameraX=std::clamp(cameraX,-6.0f,6.0f);

        if(reloadTime && SDL_GetTicks()>=reloadTime)
        {
            ammo=30;
            reloadTime=0;
        }

        drawRange();
        drawWeapon();
        drawHUD();

        SDL_RenderPresent(renderer);

        frames++;

        if(now-lastFPS>=1000)
        {
            char title[128];

            std::snprintf(title,sizeof(title),
                "Strike Zone | FPS: %d | Hits: %d | Ammo: %d",
                frames,score,ammo);

            SDL_SetWindowTitle(window,title);

            frames=0;
            lastFPS=now;
        }

        double elapsed=
            double(SDL_GetPerformanceCounter()-start)/
            SDL_GetPerformanceFrequency();

        double remaining=1000.0/120.0-elapsed*1000.0;

        if(remaining>1.0)
            SDL_Delay(Uint32(remaining));
    }

    SDL_DestroyRenderer(renderer);
    SDL_DestroyWindow(window);
    SDL_Quit();

    return 0;
}
